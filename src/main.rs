mod tests;
mod analyzer;
mod builder;
mod client;

use std::io::{self, Write};
use crate::client::unicast_handler::UnicastHandler;

fn main() {
    let handler = UnicastHandler::new("localhost", 60001);

    loop {
        match handler.list_services() {
            Ok(_) => (),
            Err(e) if e.kind() == std::io::ErrorKind::TimedOut => {
                eprintln!("Error: {}", e);
                continue;
            }
            Err(e) => {
                eprintln!("Error while refreshing the service list: {}", e);
                continue;
            }
        }

        let mut input = String::new();
        println!("Menu:");
        println!("1. Add service");
        println!("3. Quit");
        print!("Enter command: ");
        io::stdout().flush().unwrap();
        match io::stdin().read_line(&mut input) {
            Ok(_) => {
                let command: i32 = input.trim().parse().unwrap_or(0);
                match command {
                    1 => {
                        print!("Enter augmented_url (or 'quit' to return to menu): ");
                        io::stdout().flush().unwrap();
                        let mut url = String::new();
                        match io::stdin().read_line(&mut url) {
                            Ok(_) => {
                                let url = url.trim();
                                if url.to_lowercase() == "quit" {
                                    println!("Returning to menu.");
                                    continue;
                                } else if let Err(e) = handle_add_service(&handler, url) {
                                    eprintln!("Error while adding service: {}", e);
                                }
                            }
                            Err(e) => {
                                eprintln!("Error while reading user input: {}", e);
                                continue;
                            }
                        }
                    }
                    3 => {
                        println!("Exiting program.");
                        break;
                    }
                    _ => println!("Unknown command"),
                }
            }
            Err(e) => {
                eprintln!("Erreur while reading user input: {}", e);
                continue;
            }
        }
    }
}

fn handle_add_service(handler: &UnicastHandler, url: &str) -> std::io::Result<()> {
    if analyzer::AUGMENTED_URL_REGEX.is_match(url) {
        let message = handler.build_newmon_message(url);
        match handler.send_message(&message) {
            Ok(response) => {
                print!("Response from monitor: {}", response);
                Ok(())
            }
            Err(e) if e.kind() == std::io::ErrorKind::TimedOut => {
                eprintln!("Error: {}", e);
                Err(e)
            }
            Err(e) => {
                eprintln!("Error: {}", e);
                Err(e)
            }
        }
    } else {
        eprintln!("The entered URL does not match the expected format.");
        Err(std::io::Error::new(std::io::ErrorKind::InvalidInput, "Invalid URL format"))
    }
}