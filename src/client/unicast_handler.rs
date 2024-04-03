use std::time::Duration;
use tokio::io::{AsyncBufReadExt, AsyncWriteExt, BufReader, BufWriter};
use crate::analyzer::Analyzer;
use crate::builder::Builder;
use tokio_rustls::client::TlsStream;
use tokio::net::TcpStream;
use tokio::time::timeout;

pub struct UnicastHandler {
    builder: Builder,
    writer: BufWriter<tokio::io::WriteHalf<TlsStream<TcpStream>>>,
    reader: BufReader<tokio::io::ReadHalf<TlsStream<TcpStream>>>,
}

impl UnicastHandler {
    pub fn new(writer: tokio::io::WriteHalf<TlsStream<TcpStream>>, reader: tokio::io::ReadHalf<TlsStream<TcpStream>>) -> Self {
        UnicastHandler {
            builder: Builder,
            writer: BufWriter::new(writer),
            reader: BufReader::new(reader),
        }
    }

    pub async fn send_message(&mut self, message: String) -> std::io::Result<String> {
        if message.is_empty() {
            println!("Message not conform: The message is empty.");
            return Ok(String::from(""));
        }
        let analyzer = Analyzer::new();
        let groups = analyzer.get_groups(&message);
        if groups.is_empty() {
            println!("Message not conform: No groups found in the message.");
            return Ok(String::from(""));
        }
        self.writer.write_all(message.as_bytes()).await?;
        self.writer.flush().await?;
        let mut response = String::new();
        match timeout(Duration::from_secs(5), self.reader.read_line(&mut response)).await {
            Ok(result) => match result {
                Ok(_) => {
                    println!("Received from server: {}", response);
                }
                Err(e) => {
                    eprintln!("Error while reading from server: {}", e);
                    return Err(e);
                }
            },
            Err(_) => {
                println!("No service available.");
                return Err(std::io::Error::new(std::io::ErrorKind::TimedOut, "No service available"));
            }
        }
        Ok(response)
    }
    pub async fn list_services(&mut self) -> std::io::Result<()> {
        let message_listmon = self.builder.build_listmon_message();
        /*self.writer.write_all(message_listmon.as_bytes()).await?;
        self.writer.flush().await?;*/
        let response_listmon = match self.send_message(message_listmon).await {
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
            self.writer.write_all(message_request.as_bytes()).await?;
            self.writer.flush().await?;
            let mut response_request = String::new();
            match self.reader.read_line(&mut response_request).await {
                Ok(_) => {
                    println!("Received from server: {}", response_request);
                }
                Err(e) => {
                    eprintln!("Error while reading from server: {}", e);
                    return Err(e);
                }
            }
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

