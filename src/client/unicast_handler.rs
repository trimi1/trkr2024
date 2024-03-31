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

        stream.set_read_timeout(Some(std::time::Duration::from_secs(15)))?;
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
        let message_listmon = self.builder.build_listmon_message();
        let response_listmon = match self.send_message(&message_listmon) {
            Ok(response_listmon) => response_listmon,
            Err(e) if e.kind() == std::io::ErrorKind::TimedOut => {
                eprintln!("Error: {}", e);
                return Ok(());
            }
            Err(e) => return Err(e),
        };

        if response_listmon.eq(crate::analyzer::NO_SERVICES_REGEX.as_str()) {return Ok(())}

        let analyzer = Analyzer::new();
        let ids = analyzer.get_ids_from_mon(&response_listmon);
        for id in ids {
            let message_request = self.builder.build_request_message(&id);
            let response_request = self.send_message(&message_request)?;
            let groups = analyzer.get_groups(&response_request);
            if groups.contains_key("State") {
                println!("Service ID: {}, Status: {}", groups["Id"], groups["State"]);
            } else {
                println!("The server response does not contain a service ID or service state.");
            }
        }

        Ok(())
    }
}