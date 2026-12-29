use std::io::{self, Write};
use purified_mc::Menu;

fn main() {
    let mut menu = Menu::default();
    loop {
        print!("\x1b[2J\x1b[H{}", menu.render());
        println!("enter 1-5 to toggle a module, q to quit");
        print!("> ");
        if io::stdout().flush().is_err() { break; }
        let mut line = String::new();
        if io::stdin().read_line(&mut line).unwrap_or(0) == 0 { break; }
        let command = line.trim();
        if command == "q" { break; }
        if let Ok(n @ 1..=5) = command.parse::<usize>() {
            menu.toggle(n - 1);
        }
    }
}
