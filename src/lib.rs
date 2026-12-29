//! Client-side menu state, independent of Minecraft's rendering API.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum Module {
    Fps,
    Clock,
    Coordinates,
    Keystrokes,
    Hud,
}

pub const MODULES: [Module; 5] = [
    Module::Fps, Module::Clock, Module::Coordinates, Module::Keystrokes, Module::Hud,
];

impl Module {
    pub fn name(self) -> &'static str {
        match self {
            Self::Fps => "fps",
            Self::Clock => "clock",
            Self::Coordinates => "coordinates",
            Self::Keystrokes => "keystrokes",
            Self::Hud => "hud",
        }
    }
}

#[derive(Debug, Default)]
pub struct Menu {
    pub open: bool,
    pub enabled: [bool; 5],
    r: bool,
    s: bool,
    right_shift: bool,
}

#[derive(Debug, Clone, Copy)]
pub enum Key { RightShift, R, S }

impl Menu {
    /// Call on key transitions. Repeated key-down events do not retrigger.
    pub fn key(&mut self, key: Key, down: bool) {
        let was_chord = self.r && self.s;
        let shift_pressed = matches!(key, Key::RightShift) && down && !self.right_shift;
        match key {
            Key::RightShift => self.right_shift = down,
            Key::R => self.r = down,
            Key::S => self.s = down,
        }
        if shift_pressed || (!was_chord && self.r && self.s) {
            self.open = !self.open;
        }
    }

    pub fn toggle(&mut self, index: usize) -> bool {
        if let Some(value) = self.enabled.get_mut(index) {
            *value = !*value;
            true
        } else {
            false
        }
    }

    pub fn render(&self) -> String {
        let mut out = String::from("=== purified-mc ===\n");
        for (i, module) in MODULES.iter().enumerate() {
            let status = if self.enabled[i] { "on" } else { "off" };
            out.push_str(&format!("{}. {:<12} [{}]\n", i + 1, module.name(), status));
        }
        out
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    #[test]
    fn shift_toggles_once_per_press() {
        let mut menu = Menu::default();
        menu.key(Key::RightShift, true);
        menu.key(Key::RightShift, true);
        assert!(menu.open);
        menu.key(Key::RightShift, false);
        menu.key(Key::RightShift, true);
        assert!(!menu.open);
    }
    #[test]
    fn chord_toggles_once_per_chord() {
        let mut menu = Menu::default();
        menu.key(Key::R, true);
        menu.key(Key::S, true);
        menu.key(Key::S, true);
        assert!(menu.open);
        menu.key(Key::R, false);
        menu.key(Key::R, true);
        assert!(!menu.open);
    }
    #[test]
    fn module_toggle_is_bounded() {
        let mut menu = Menu::default();
        assert!(menu.toggle(0));
        assert!(menu.enabled[0]);
        assert!(!menu.toggle(5));
    }
}
