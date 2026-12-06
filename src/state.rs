//! core/State.java: on and off.

#[derive(Clone, Copy, Debug, PartialEq, Eq, Hash)]
pub enum State {
    On,
    Off,
}

impl State {
    pub fn by_name(s: &str) -> State {
        match s {
            "on" | "On" => State::On,
            "off" | "Off" => State::Off,
            _ => panic!("no state {s:?}"),
        }
    }
    pub fn name(self) -> &'static str {
        match self {
            State::On => "on",
            State::Off => "off",
        }
    }
    pub fn is_on(self) -> bool {
        self == State::On
    }
    pub fn is_off(self) -> bool {
        self == State::Off
    }
}
