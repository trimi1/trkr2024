#[cfg(test)]
mod tests {
    use crate::analyzer::Analyzer;


    #[cfg(test)]
    mod tests {
        use crate::analyzer::URL_REGEX;

        #[test]
        fn test_get_url_only_https() {
            let url = "https://www.swilabus.com/trkr1";
            assert!(URL_REGEX.is_match(url), "URL_REGEX failed to match the URL");
        }

        #[test]
        fn test_get_url_only_snmp() {
            let url = "snmp://superswila:TeamG0D$wila#iLikeGodSWILA2024@v3.swi.la:6161/1.3.6.1.4.1.2021.4.11.0";
            assert!(URL_REGEX.is_match(url), "URL_REGEX failed to match the URL");
        }
    }
    #[test]
    fn test_get_aurl_matches_snmp() {
        let analyzer = Analyzer::new();
        let message = "snmp1!snmp://superswila:TeamG0D$wila#iLikeGodSWILA2024@v3.swi.la:6161/1.3.6.1.4.1.2021.4.11.0!10000!99999999";
        let groups = analyzer.get_groups(message);

        assert_eq!(groups.get("Id").unwrap_or(&"Default".to_string()), "snmp1");
        assert_eq!(groups.get("Url").unwrap_or(&"Default".to_string()), "snmp://superswila:TeamG0D$wila#iLikeGodSWILA2024@v3.swi.la:6161/1.3.6.1.4.1.2021.4.11.0");
        assert_eq!(groups.get("Min").unwrap_or(&"Default".to_string()), "10000");
        assert_eq!(groups.get("Max").unwrap_or(&"Default".to_string()), "99999999");
    }

    #[test]
    fn test_get_aurl_matches_http() {
        let analyzer = Analyzer::new();
        let message = "http3!https://www.swilabus.com/trkr1!402!1700";
        let groups = analyzer.get_groups(message);

        assert_eq!(groups.get("Id").unwrap(), "http3");
        assert_eq!(groups.get("Url").unwrap(), "https://www.swilabus.com/trkr1");
        assert_eq!(groups.get("Min").unwrap(), "402");
        assert_eq!(groups.get("Max").unwrap(), "1700");
    }

    #[test]
    fn test_get_groups_for_respond_message() {
        let analyzer = Analyzer::new();
        let message = "RESPOND 12345 https://www.swilabus.com/ OK\r\n";
        let groups = analyzer.get_groups(message);

        assert_eq!(groups.get("Type").unwrap(), "RESPOND");
        assert_eq!(groups.get("Id").unwrap(), "12345");
        assert_eq!(groups.get("Url").unwrap(), "https://www.swilabus.com/");
        assert_eq!(groups.get("State").unwrap(), "OK");
    }

    #[test]
    fn test_get_groups_for_mon_message() {
        let analyzer = Analyzer::new();
        let message = "MON http1 http2\r\n";
        let groups = analyzer.get_groups(message);

        assert_eq!(groups.get("Type").unwrap(), "MON");
        assert_eq!(groups.get("Id").unwrap(), " http1 http2");
    }

    #[test]
    fn test_get_groups_for_newmon_message_negative() {
        let analyzer = Analyzer::new();
        let message = "-ERR Hello\r\n";
        let groups = analyzer.get_groups(message);

        assert_eq!(groups.get("StateNegative").unwrap(), "-ERR");
        assert_eq!(groups.get("MessageForNegative").unwrap(), "Hello");
    }

    #[test]
    fn test_get_groups_for_newmon_message_positive() {
        let analyzer = Analyzer::new();
        let message = "+OK Hello\r\n";
        let groups = analyzer.get_groups(message);

        assert_eq!(groups.get("StatePositive").unwrap(), "+OK");
        assert_eq!(groups.get("MessageForPositive").unwrap(), "Hello");
    }
}