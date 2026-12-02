#include <bridger/core/parallel.hpp>

namespace bridger {

usize resolve_thread_count(usize requested) noexcept {
    return requested == 0 ? 1 : requested;
}

void parallel_for(usize count, usize /*threads*/, const std::function<void(usize)>& fn) {
    for (usize i = 0; i < count; ++i) {
        fn(i);
    }
}

} // namespace bridger
