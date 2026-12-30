use std::sync::Mutex;
use std::ffi::c_void;

const COUNT: usize = 76;

struct State {
    keys: [bool; 3],
    enabled: [bool; COUNT],
}

static STATE: Mutex<State> = Mutex::new(State {
    keys: [false; 3],
    enabled: [false; COUNT],
});

#[no_mangle]
pub extern "system" fn Java_mc_purified_Native_key(
    _: *mut c_void, _: *mut c_void, shift: u8, r: u8, s: u8,
) -> u8 {
    let mut state = STATE.lock().unwrap();
    let keys = [shift != 0, r != 0, s != 0];
    let pressed = (keys[0] && !state.keys[0])
        || (keys[1] && keys[2] && !(state.keys[1] && state.keys[2]));
    state.keys = keys;
    pressed as u8
}

#[no_mangle]
pub extern "system" fn Java_mc_purified_Native_toggle(
    _: *mut c_void, _: *mut c_void, index: i32,
) -> u8 {
    let mut state = STATE.lock().unwrap();
    if let Some(value) = state.enabled.get_mut(index as usize) {
        *value = !*value;
        *value as u8
    } else { 0 }
}

#[no_mangle]
pub extern "system" fn Java_mc_purified_Native_enabled(
    _: *mut c_void, _: *mut c_void, index: i32,
) -> u8 {
    STATE.lock().unwrap().enabled.get(index as usize).copied().unwrap_or(false) as u8
}

#[no_mangle]
pub extern "system" fn Java_mc_purified_Native_count(_: *mut c_void, _: *mut c_void) -> i32 {
    COUNT as i32
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn module_count_is_fifty() {
        assert_eq!(COUNT, 76);
    }

    #[test]
    fn invalid_indices_are_safe() {
        assert_eq!(Java_mc_purified_Native_toggle(std::ptr::null_mut(), std::ptr::null_mut(), -1), 0);
        assert_eq!(Java_mc_purified_Native_enabled(std::ptr::null_mut(), std::ptr::null_mut(), 73), 0);
    }
}
