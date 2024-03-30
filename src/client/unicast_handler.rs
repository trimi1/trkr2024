use std::net::{TcpStream};
use std::io::{Read, Write};
use crate::analyzer::Analyzer;
use crate::builder::Builder;

pub struct UnicastHandler {
    sender_address: String,
    builder: Builder,
}

impl UnicastHandler {
    pub fn new(ip_address: &str, sender_port: u16) -> Self {
        UnicastHandler {
            sender_address: format!("{}:{}", ip_address, sender_port),
            builder: Builder,
        }
    }

    //SEND MESSAGE
    pub fn build_newmon_message(&self, augmented_url: &str) -> String {
        self.builder.build_newmon_message(augmented_url)
    }

    pub fn build_listmon_message(&self) -> String {
        self.builder.build_listmon_message()
    }

    pub fn build_request_message(&self, id: &str) -> String {
        self.builder.build_request_message(id)
    }

    pub fn send_message(&self, message: &str) -> std::io::Result<String> {
        if message.is_empty() {
            println!("Message not conform: The message is empty.");
            return Ok(String::from(""));
        }

        let analyzer = Analyzer::new();
        let groups = analyzer.get_groups(message);
        if groups.is_empty() {
            println!("Message not conform: No groups found in the message.");
            return Ok(String::from(""));
        }

        let mut stream = match TcpStream::connect(&self.sender_address) {
            Ok(stream) => stream,
            Err(_) => {
                return Err(std::io::Error::new(std::io::ErrorKind::Other, "Couldn't connect to monitor. Start the monitor if it hasn't been started yet."));
            }
        };

        stream.set_read_timeout(Some(std::time::Duration::from_secs(1000)))?;
        stream.write_all(message.as_bytes())?;
        stream.flush()?;
        print!("Message sent: {}", message);
        let mut buffer = [0; 512];
        let bytes_read = match stream.read(&mut buffer) {
            Ok(bytes) => bytes,
            Err(e) if e.kind() == std::io::ErrorKind::TimedOut => {
                return Err(std::io::Error::new(std::io::ErrorKind::TimedOut, "Monitor took too long to respond (10s)..."));
            }
            Err(e) => return Err(e),
        };
        let response = String::from_utf8_lossy(&buffer[..bytes_read]).into_owned();
        print!("Response received: {}\n", response);
        Ok(response)
    }
    pub fn list_services(&self) -> std::io::Result<()> {
        let message = self.build_listmon_message();
        let response = match self.send_message(&message) {
            Ok(response) => response,
            Err(e) if e.kind() == std::io::ErrorKind::TimedOut => {
                eprintln!("Error: {}", e);
                return Ok(());
            }
            Err(e) => return Err(e),
        };

        if response.eq(crate::analyzer::NO_SERVICES_REGEX.as_str()) {return Ok(())}

        let analyzer = Analyzer::new();
        let ids = analyzer.get_ids_from_mon(&response);
        for id in ids {
            let message = self.build_request_message(&id);
            let response = self.send_message(&message)?;
            let groups = analyzer.get_groups(&response);
            if groups.contains_key("Id") && groups.contains_key("State") {
                println!("Service ID: {}, Status: {}", groups["Id"], groups["State"]);
            } else {
                println!("The server response does not contain a service ID or service state.");
            }
        }

        Ok(())
    }
}