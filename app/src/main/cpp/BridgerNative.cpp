#include <jni.h>

#include <bridger/core/block_registry.hpp>
#include <bridger/core/block_state.hpp>
#include <bridger/core/structure.hpp>
#include <bridger/formats/bedrock/mcworld/bedrock_world.hpp>
#include <bridger/translate/mapping_data.hpp>
#include <bridger/translate/targets.hpp>

#include <atomic>
#include <chrono>
#include <filesystem>
#include <limits>
#include <memory>
#include <span>
#include <stdexcept>
#include <string>
#include <system_error>
#include <utility>
#include <vector>

namespace {

class ScopedTempDirectory {
public:
    explicit ScopedTempDirectory(const std::filesystem::path& parent) {
        static std::atomic<unsigned long long> sequence{0};
        std::filesystem::create_directories(parent);
        for (int attempt = 0; attempt < 20; ++attempt) {
            const auto ticks = std::chrono::steady_clock::now().time_since_epoch().count();
            path_ = parent / ("minehub-bridger-" + std::to_string(ticks) + "-" +
                              std::to_string(sequence.fetch_add(1, std::memory_order_relaxed)));
            std::error_code ec;
            if (std::filesystem::create_directory(path_, ec)) return;
            if (ec && ec != std::errc::file_exists) {
                throw std::runtime_error("Cannot create Bridger temporary directory");
            }
        }
        throw std::runtime_error("Cannot allocate a unique Bridger temporary directory");
    }

    ~ScopedTempDirectory() {
        std::error_code ignored;
        if (!path_.empty()) std::filesystem::remove_all(path_, ignored);
    }

    const std::filesystem::path& path() const noexcept { return path_; }

private:
    std::filesystem::path path_;
};

std::string to_utf8(JNIEnv* env, jstring value) {
    if (value == nullptr) throw std::runtime_error("World name is missing");
    const char* chars = env->GetStringUTFChars(value, nullptr);
    if (chars == nullptr) throw std::runtime_error("Cannot read world name");
    std::string result(chars);
    env->ReleaseStringUTFChars(value, chars);
    return result;
}

void throw_java(JNIEnv* env, const char* message) {
    jclass exception_class = env->FindClass("java/lang/IllegalStateException");
    if (exception_class != nullptr) env->ThrowNew(exception_class, message);
}

bridger::StateId intern_state(const std::shared_ptr<bridger::BlockStateRegistry>& registry,
                              const char* canonical_name) {
    auto parsed = bridger::BlockState::parse(canonical_name);
    if (!parsed) throw std::runtime_error(std::string("Invalid Bridger block state: ") + canonical_name);
    return registry->intern(parsed.value());
}

std::vector<bridger::u8> create_world(
    const std::string& level_name, long long seed,
    const std::filesystem::path& cache_directory,
    int game_type, int difficulty, bool hardcore,
    const std::string& world_type) {
    using namespace bridger;
    using namespace bridger::formats::bedrock;
    using namespace bridger::translate;

    if (game_type < 0 || game_type > 2) {
        throw std::runtime_error("Invalid game mode");
    }
    if (difficulty < 0 || difficulty > 3) {
        throw std::runtime_error("Invalid difficulty");
    }
    if (hardcore && (game_type != 0 || difficulty != 3)) {
        throw std::runtime_error("Hardcore requires Survival and Hard difficulty");
    }

    auto mapping_result = MappingData::embedded();
    if (!mapping_result) throw std::runtime_error("Bridger mapping data could not be loaded");
    const MappingData* mapping = mapping_result.value();

    auto targets_result = BedrockTargets::embedded();
    if (!targets_result) throw std::runtime_error("Bridger Bedrock targets could not be loaded");
    const BedrockTargets* targets = targets_result.value();
    const BedrockTarget& target = targets->pinned();

    auto block_registry = std::make_shared<BlockStateRegistry>();
    auto biome_registry = std::make_shared<BiomeRegistry>();


    const StateId air_id = kAirStateId;
    const StateId bedrock_id = intern_state(block_registry, "minecraft:bedrock");
    const StateId dirt_id = intern_state(block_registry, "minecraft:dirt");
    const StateId grass_id = intern_state(block_registry, "minecraft:grass_block");
    const StateId stone_id = intern_state(block_registry, "minecraft:stone");
    const StateId log_id = intern_state(block_registry, "minecraft:oak_log");
    const StateId leaves_id = intern_state(block_registry, "minecraft:oak_leaves");
    const StateId planks_id = intern_state(block_registry, "minecraft:oak_planks");
    const StateId glass_id = intern_state(block_registry, "minecraft:glass");
    const StateId farmland_id = intern_state(block_registry, "minecraft:farmland");
    const StateId wheat_id = intern_state(block_registry, "minecraft:wheat");
    const StateId water_id = intern_state(block_registry, "minecraft:water");
    const StateId torch_id = intern_state(block_registry, "minecraft:torch");
    const StateId coal_ore_id = intern_state(block_registry, "minecraft:coal_ore");
    const StateId iron_ore_id = intern_state(block_registry, "minecraft:iron_ore");
    const StateId deepslate_id = intern_state(block_registry, "minecraft:deepslate");

    SourceVersion source_version;
    source_version.edition = Edition::Bedrock;
    source_version.data_version = mapping->bedrock_block_version();

    const bool islands_challenge = world_type == "عالم الجزر";
    const bool kingdoms_challenge = world_type == "عالم الممالك";
    const bool forest_challenge = world_type == "عالم الغابات";
    const bool survival_challenge = world_type == "عالم البقاء";
    const bool caves_challenge = world_type == "عالم الكهوف";

    // Legacy branches are disabled: the UI now exposes five world types only.
    const bool building_challenge = false;
    const bool sky_challenge = false;
    const bool villager_challenge = false;

    if (!islands_challenge && !kingdoms_challenge && !forest_challenge &&
        !survival_challenge && !caves_challenge) {
        throw std::runtime_error("Unsupported MineHub challenge world type");
    }

    const u32 size_x = (kingdoms_challenge || forest_challenge) ? 48 : 32;
    const u32 size_y = (kingdoms_challenge ? 32 :
                       (islands_challenge || forest_challenge || caves_challenge ? 24 : 16));
    const u32 size_z = size_x;

    auto structure_result = Structure::create(
        block_registry, biome_registry, Extent{size_x, size_y, size_z}, source_version);
    if (!structure_result) {
        throw std::runtime_error("Bridger could not allocate the challenge terrain");
    }
    Structure structure = std::move(structure_result.value());

    auto put = [&](i32 x, i32 y, i32 z, StateId id) {
        if (!structure.set_block({x, y, z}, id)) {
            throw std::runtime_error("Bridger could not place a challenge block");
        }
    };

    BlockPos spawn{16, -59, 16};
    BlockPos origin{0, -64, 0};

    if (islands_challenge) {
        // Water surrounding three separate islands.
        for (i32 z = 0; z < 32; ++z) {
            for (i32 x = 0; x < 32; ++x) {
                put(x, 4, z, water_id);
            }
        }

        const i32 centers[3][3] = {
            {9, 9, 6}, {23, 9, 5}, {16, 23, 5}
        };

        for (const auto& island : centers) {
            const i32 cx = island[0];
            const i32 cz = island[1];
            const i32 radius = island[2];

            for (i32 z = 0; z < 32; ++z) {
                for (i32 x = 0; x < 32; ++x) {
                    const i32 dx = x - cx;
                    const i32 dz = z - cz;
                    const i32 distance = dx * dx + dz * dz;
                    if (distance > radius * radius) continue;

                    put(x, 5, z, stone_id);
                    put(x, 6, z, dirt_id);
                    put(x, 7, z, dirt_id);
                    put(x, 8, z, grass_id);
                }
            }
        }

        // A small tree on the main island.
        for (i32 y = 9; y <= 12; ++y) put(9, y, 9, log_id);
        for (i32 z = 7; z <= 11; ++z) {
            for (i32 x = 7; x <= 11; ++x) {
                const i32 dx = x - 9;
                const i32 dz = z - 9;
                if (dx * dx + dz * dz <= 5) {
                    put(x, 11, z, leaves_id);
                    put(x, 12, z, leaves_id);
                }
            }
        }

        spawn = {9, -55, 9};
    }

    if (kingdoms_challenge) {
        // Large grassy kingdom island.
        for (i32 z = 0; z < 48; ++z) {
            for (i32 x = 0; x < 48; ++x) {
                put(x, 2, z, stone_id);
                put(x, 3, z, dirt_id);
                put(x, 4, z, grass_id);
            }
        }

        // Outer defensive walls.
        for (i32 y = 5; y <= 9; ++y) {
            for (i32 i = 5; i <= 42; ++i) {
                put(i, y, 5, stone_id);
                put(i, y, 42, stone_id);
                put(5, y, i, stone_id);
                put(42, y, i, stone_id);
            }
        }

        // Four corner towers.
        const i32 tower_positions[4][2] = {
            {5, 5}, {42, 5}, {5, 42}, {42, 42}
        };

        for (const auto& tower : tower_positions) {
            for (i32 y = 5; y <= 17; ++y) {
                for (i32 z = tower[1] - 1; z <= tower[1] + 1; ++z) {
                    for (i32 x = tower[0] - 1; x <= tower[0] + 1; ++x) {
                        put(x, y, z, stone_id);
                    }
                }
            }
        }

        // Central castle.
        for (i32 y = 5; y <= 11; ++y) {
            for (i32 z = 17; z <= 30; ++z) {
                for (i32 x = 17; x <= 30; ++x) {
                    const bool wall = x == 17 || x == 30 ||
                                      z == 17 || z == 30;
                    if (wall) put(x, y, z, planks_id);
                }
            }
        }

        for (i32 z = 17; z <= 30; ++z) {
            for (i32 x = 17; x <= 30; ++x) {
                put(x, 12, z, planks_id);
            }
        }

        spawn = {24, -59, 24};
    }

    if (forest_challenge) {
        // Grassland with a varied forest floor.
        for (i32 z = 0; z < 48; ++z) {
            for (i32 x = 0; x < 48; ++x) {
                put(x, 3, z, stone_id);
                put(x, 4, z, dirt_id);
                put(x, 5, z, grass_id);
            }
        }

        // Deterministic tree placement.
        for (i32 z = 3; z < 45; z += 5) {
            for (i32 x = 3; x < 45; x += 5) {
                if ((x * 7 + z * 11) % 4 == 0) continue;

                const i32 height = 4 + ((x + z) % 3);
                for (i32 y = 6; y < 6 + height; ++y) {
                    put(x, y, z, log_id);
                }

                const i32 top = 5 + height;
                for (i32 ly = top - 2; ly <= top; ++ly) {
                    const i32 radius = ly == top ? 1 : 2;
                    for (i32 lz = z - radius; lz <= z + radius; ++lz) {
                        for (i32 lx = x - radius; lx <= x + radius; ++lx) {
                            if (lx < 0 || lx >= 48 || lz < 0 || lz >= 48) continue;
                            const i32 dx = lx - x;
                            const i32 dz = lz - z;
                            if (dx * dx + dz * dz <= radius * radius + 1) {
                                put(lx, ly, lz, leaves_id);
                            }
                        }
                    }
                }
            }
        }

        // Clear a small spawn area.
        for (i32 y = 6; y <= 12; ++y) {
            for (i32 z = 21; z <= 27; ++z) {
                for (i32 x = 21; x <= 27; ++x) {
                    put(x, y, z, air_id);
                }
            }
        }

        spawn = {24, -58, 24};
    }

    if (building_challenge) {
        origin = {0, -60, 0};
        const i32 platform_size = 64;

        for (i32 z = 0; z < platform_size; ++z) {
            for (i32 x = 0; x < platform_size; ++x) {
                const bool border = x == 0 || z == 0 ||
                    x == platform_size - 1 || z == platform_size - 1;
                put(x, 0, z, border ? stone_id : grass_id);
            }
        }

        spawn = {32, -59, 32};
    }

    if (survival_challenge) {
        for (i32 y = 0; y <= 8; ++y) {
            const i32 radius = y == 0 ? 4 :
                               (y == 1 ? 6 : (y <= 5 ? 10 :
                               (y == 6 ? 11 : (y == 7 ? 12 : 13))));
            for (i32 z = 0; z < 32; ++z) {
                for (i32 x = 0; x < 32; ++x) {
                    const i32 dx = x - 16;
                    const i32 dz = z - 16;
                    if (dx * dx + dz * dz > radius * radius) continue;

                    const StateId block = y == 8 ? grass_id :
                                          (y == 7 ? dirt_id : stone_id);
                    put(x, y, z, block);
                }
            }
        }

        for (i32 y = 9; y <= 12; ++y) put(23, y, 16, log_id);

        for (i32 y = 11; y <= 13; ++y) {
            for (i32 z = 13; z <= 19; ++z) {
                for (i32 x = 20; x <= 26; ++x) {
                    const i32 dx = x - 23;
                    const i32 dy = y - 12;
                    const i32 dz = z - 16;
                    if (dx * dx + dy * dy + dz * dz <= 9) {
                        put(x, y, z, leaves_id);
                    }
                }
            }
        }

        spawn = {12, -55, 16};
    }

    if (sky_challenge) {
        for (i32 y = 44; y <= 51; ++y) {
            const i32 radius = y <= 45 ? 4 :
                               (y <= 47 ? 7 : (y <= 49 ? 10 :
                               (y == 50 ? 11 : 12)));
            for (i32 z = 0; z < 32; ++z) {
                for (i32 x = 0; x < 32; ++x) {
                    const i32 dx = x - 16;
                    const i32 dz = z - 16;
                    if (dx * dx + dz * dz > radius * radius) continue;

                    const StateId block = y == 51 ? grass_id :
                                          (y == 50 ? dirt_id : stone_id);
                    put(x, y, z, block);
                }
            }
        }

        spawn = {16, -12, 16};
    }

    if (villager_challenge) {
        for (i32 z = 0; z < 48; ++z) {
            for (i32 x = 0; x < 48; ++x) {
                put(x, 2, z, dirt_id);
                put(x, 3, z, dirt_id);
                put(x, 4, z, grass_id);
            }
        }

        auto build_house = [&](i32 start_x, i32 start_z) {
            for (i32 z = 0; z < 7; ++z) {
                for (i32 x = 0; x < 7; ++x) {
                    put(start_x + x, 5, start_z + z, planks_id);
                }
            }

            for (i32 y = 6; y <= 8; ++y) {
                for (i32 z = 0; z < 7; ++z) {
                    for (i32 x = 0; x < 7; ++x) {
                        const bool wall = x == 0 || x == 6 || z == 0 || z == 6;
                        if (!wall) continue;

                        if (z == 0 && x == 3 && y <= 7) continue;

                        const bool corner = (x == 0 || x == 6) &&
                                            (z == 0 || z == 6);
                        const bool window = y == 7 &&
                            ((z == 0 && (x == 1 || x == 5)) ||
                             (z == 6 && (x == 1 || x == 5)));

                        put(start_x + x, y, start_z + z,
                            corner ? log_id : (window ? glass_id : planks_id));
                    }
                }
            }

            for (i32 z = 0; z < 7; ++z) {
                for (i32 x = 0; x < 7; ++x) {
                    put(start_x + x, 9, start_z + z, planks_id);
                }
            }
        };

        build_house(7, 7);
        build_house(31, 7);
        build_house(7, 31);
        build_house(31, 31);

        for (i32 z = 20; z <= 27; ++z) {
            for (i32 x = 20; x <= 27; ++x) {
                if (x == 23 && z == 23) {
                    put(x, 5, z, water_id);
                } else {
                    put(x, 5, z, farmland_id);
                    put(x, 6, z, wheat_id);
                }
            }
        }

        spawn = {24, -59, 16};
    }

    if (caves_challenge) {
        for (i32 y = 0; y <= 13; ++y) {
            for (i32 z = 0; z < 32; ++z) {
                for (i32 x = 0; x < 32; ++x) {
                    const i32 dx = x - 16;
                    const i32 dy = y - 8;
                    const i32 dz = z - 18;

                    const bool chamber = dx * dx * 2 + dy * dy * 3 +
                                         dz * dz <= 105;
                    const bool entrance_tunnel =
                        x >= 14 && x <= 18 && y >= 5 && y <= 9 && z <= 15;

                    if (chamber || entrance_tunnel) continue;

                    StateId block = stone_id;
                    if ((x * 7 + z * 3 + y) % 41 == 0) {
                        block = coal_ore_id;
                    } else if ((x * 5 + z * 11 + y) % 67 == 0) {
                        block = iron_ore_id;
                    } else if (y <= 2) {
                        block = deepslate_id;
                    }

                    put(x, y, z, block);
                }
            }
        }

        for (i32 z = 0; z < 32; ++z) {
            for (i32 x = 0; x < 32; ++x) {
                put(x, 14, z, dirt_id);
                put(x, 15, z, grass_id);
            }
        }

        put(10, 8, 16, torch_id);
        put(21, 8, 20, torch_id);

        spawn = {16, -48, 28};
    }

    NewWorldOptions options;
    options.level.level_name = level_name.empty() ? "MineHub World" : level_name;
    options.level.hardcore = hardcore;
    options.level.game_type = game_type;
    options.level.difficulty = difficulty;
    options.level.random_seed = static_cast<i64>(seed);
    options.level.spawn = spawn;
    options.level.flat_world_layers = default_flat_world_layers();
    options.level.version = target.version;
    options.level.network_version = target.protocol;
    options.level.storage_version = target.storage_version;
    options.origin = origin;
    options.flat_layers = {{bedrock_id, 1}, {dirt_id, 2}, {grass_id, 1}};
    options.air_state = air_id;
    options.air_replaces = !building_challenge;
    options.chunk_version = static_cast<u8>(target.chunk_version);
    options.default_biome = 1;

    const StateNbtFn state_nbt = [block_registry, mapping, targets, &target](u32 state_id)
        -> Result<std::span<const u8>> {
        const BlockState& state = block_registry->get(state_id);
        const auto java_state = mapping->find_java_state(state);
        if (!java_state) {
            return make_error(ErrorCode::InvalidArgument,
                              "Block state is absent from the Java mapping: " + state.id());
        }
        const BedrockStateIndex bedrock_index = mapping->map(*java_state).bedrock;
        if (bedrock_index >= mapping->bedrock_state_count()) {
            return make_error(ErrorCode::InvalidArgument,
                              "Java mapping has an invalid Bedrock state: " + state.id());
        }
        return targets->state_nbt(target, bedrock_index, *mapping);
    };

    ScopedTempDirectory work(cache_directory);
    auto world_result = write_new_world(structure, options, state_nbt, work.path());
    if (!world_result) throw std::runtime_error("Bridger failed to write the .mcworld archive: " + world_result.error().describe());

    auto archive = std::move(world_result.value());

    ScopedTempDirectory validation_work(cache_directory);
    auto validation = validate_mcworld(archive, validation_work.path());
    if (!validation) {
        throw std::runtime_error(
            "Bridger generated an invalid .mcworld archive: " +
            validation.error().describe());
    }

    return archive;
}

} // namespace

extern "C" JNIEXPORT jbyteArray JNICALL
Java_com_legend_mc_BridgerEngine_nativeCreateWorld(
    JNIEnv* env, jobject /*thiz*/, jstring world_name,
    jlong seed, jstring cache_directory,
    jint game_type, jint difficulty, jboolean hardcore,
    jstring world_type) {
    try {
        const std::string name = to_utf8(env, world_name);
        const std::filesystem::path cache_path(to_utf8(env, cache_directory));
        const std::vector<bridger::u8> bytes = create_world(
            name, static_cast<long long>(seed), cache_path,
            static_cast<int>(game_type), static_cast<int>(difficulty),
            hardcore == JNI_TRUE, to_utf8(env, world_type));
        if (bytes.size() > static_cast<std::size_t>(std::numeric_limits<jsize>::max())) {
            throw std::runtime_error("Generated world is too large to return to Android");
        }
        jbyteArray output = env->NewByteArray(static_cast<jsize>(bytes.size()));
        if (output == nullptr) return nullptr;
        if (!bytes.empty()) {
            env->SetByteArrayRegion(output, 0, static_cast<jsize>(bytes.size()),
                                    reinterpret_cast<const jbyte*>(bytes.data()));
        }
        return output;
    } catch (const std::exception& error) {
        throw_java(env, error.what());
        return nullptr;
    } catch (...) {
        throw_java(env, "Unknown error while creating the Bedrock world");
        return nullptr;
    }
}
