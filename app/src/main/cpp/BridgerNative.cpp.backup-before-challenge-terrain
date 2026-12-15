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

    SourceVersion source;
    source.edition = Edition::Bedrock;
    source.data_version = mapping->bedrock_block_version();
    const bool building_challenge = world_type == "عالم البناء";
    const i32 platform_size = building_challenge ? 64 : 16;

    auto structure_result = Structure::create(
        block_registry, biome_registry,
        Extent{static_cast<u32>(platform_size), 1, static_cast<u32>(platform_size)},
        source);
    if (!structure_result) throw std::runtime_error("Bridger could not allocate the starter structure");
    Structure structure = std::move(structure_result.value());

    for (i32 z = 0; z < platform_size; ++z) {
        for (i32 x = 0; x < platform_size; ++x) {
            const bool border = x == 0 || z == 0 ||
                                x == platform_size - 1 || z == platform_size - 1;
            const StateId block_id = building_challenge
                ? (border ? stone_id : grass_id)
                : stone_id;

            if (!structure.set_block({x, 0, z}, block_id)) {
                throw std::runtime_error("Bridger could not place the world platform");
            }
        }
    }

    NewWorldOptions options;
    options.level.level_name = level_name.empty() ? "MineHub World" : level_name;
    options.level.hardcore = hardcore;
    options.level.game_type = game_type;
    options.level.difficulty = difficulty;
    options.level.random_seed = static_cast<i64>(seed);
    options.level.spawn = building_challenge
        ? BlockPos{platform_size / 2, -59, platform_size / 2}
        : BlockPos{0, -59, 0};
    options.level.flat_world_layers = default_flat_world_layers();
    options.level.version = target.version;
    options.level.network_version = target.protocol;
    options.level.storage_version = target.storage_version;
    options.origin = {0, -60, 0};
    options.flat_layers = {{bedrock_id, 1}, {dirt_id, 2}, {grass_id, 1}};
    options.air_state = air_id;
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
