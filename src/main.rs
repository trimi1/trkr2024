mod tests;
mod analyzer;
mod builder;
mod client;
use std::{fs, sync::Arc};

use tokio_rustls::{
    rustls::{ClientConfig, RootCertStore},
    TlsConnector,
};

use tokio::io::{split};
use tokio::net::TcpStream;
use std::io::{self, Write};
use crate::client::unicast_handler::UnicastHandler;

#[tokio::main]
async fn main() {
    // Ask the user for the server address and port
    print!("Indiquez l'adresse serveur et le port (format: address:port): ");
    io::stdout().flush().unwrap();
    let mut server_address = String::new();

    io::stdin().read_line(&mut server_address).expect("Failed to read line");

    let mut root_cert_store = RootCertStore::empty();
    let main_certificate = fs::read("src/certificates/certificateG1TLS.der")
        .expect("Unable to access the main certificateG1TLS").into();

    let intermediate_certificate = fs::read("src/certificates/intermediateG21TLS.der")
        .expect("Unable to access the intermediate intermediateG21").into();

    root_cert_store.add(main_certificate)
        .expect("Unable to parse the main certificate");

    root_cert_store.add(intermediate_certificate)
        .expect("Unable to parse the intermediate certificate");

    let client_config = ClientConfig::builder()
        .with_root_certificates(root_cert_store)
        .with_no_client_auth();

    let connector = TlsConnector::from(Arc::new(client_config));
    let stream = TcpStream::connect(server_address.trim())
        .await
        .expect("Tcp connection failed.");

    let server_name = "Nougat.labo24.swilabus.com".try_into().unwrap();
    let stream = connector
        .connect(server_name, stream)
        .await
        .expect("Tls creation failed.");

    let (reader, writer) = split(stream);
    let mut handler = UnicastHandler::new(writer, reader);
    loop {
        match handler.list_services().await {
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
        println!("2. Refresh");
        println!("3. Quit");
        print!("Enter command: ");
        io::stdout().flush().unwrap();
        match io::stdin().read_line(&mut input) {
            Ok(_) => {
                let command: i32 = input.trim().parse().unwrap_or(0);
                match command {
                    1 => {
                        print!("Enter augmented_url (or type 'return' to return to menu): ");
                        io::stdout().flush().unwrap();
                        let mut url = String::new();
                        match io::stdin().read_line(&mut url) {
                            Ok(_) => {
                                let url = url.trim();
                                if url.to_lowercase() == "return" {
                                    println!("Returning to menu.");
                                    continue;
                                } else if let Err(e) = handle_add_service(&mut handler, url).await {
                                    eprintln!("Error while adding service: {}", e);
                                }
                            }
                            Err(e) => {
                                eprintln!("Error while reading user input: {}", e);
                                continue;
                            }
                        }
                    }
                    2 => continue,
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
async fn handle_add_service(handler: &mut UnicastHandler, url: &str) -> std::io::Result<()> {
    if analyzer::AUGMENTED_URL_REGEX.is_match(url) {
        let message= builder::Builder.build_newmon_message(url);
        match handler.send_message(message).await {
            Ok(_) => Ok(()),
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
