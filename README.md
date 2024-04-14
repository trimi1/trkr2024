
# Monitor Daemon

Le Monitor est la partie qui fait le lien entre les sondes et les clients, ils se charge de répondre aux demandes et de fournir les informations nécéssaires.




## Prérequis
- Java version 21



## Installation

- Cloner le projet depuis le répertoire distant : 
  git clone https://github.com/SxYxuse/Monitor.git
    
## Configuration

```json
{
  "multicastAddress": "224.0.0.254", //Adresse multicast
  "multicastPort": 60202, //Port multicast
  "multicastInterface": "en0", //Interface réseau à utiliser
  "clientPort": 60001, //Le port du client
  "tls": false, //Active le TLS
  "aesKey": "EPCtxxGqG1HUvD1LWaAbjLp+iU57QoKtcwn/yX8yM0g=", //La clé de chiffrement aes
  "protocolsDelay": {//Délais auquels les sondes vont monitorer les services donnés
    "snmp": 120,
    "https": 120,
    "imap": 120
  },
  "probes": {} //Liste des services connus du monitor
}
```
Exemple d'url pour les services
```json
"http1": "http1!https://www.swilabus.com/!0!1500",
    "http2": "http2!https://www.swilabus.be/!0!2000",
    "http3": "http3!https://www.swilabus.com/trkr1!0!1700",
    "http4": "http4!https://www.swilabus.com/trkr2!0!1800",
    "snmp1": "snmp1!snmp://superswila:TeamG0D$wila#iLikeGodSWILA2024@v3.swi.la:6161/1.3.6.1.4.1.2021.4.11.0!10000!99999999",
    "snmp2": "snmp2!snmp://1amMemb3r0fTe4mSWILA@trkr.swilabus.com:161/1.3.6.1.4.1.2021.11.11.0!10!99999999",
    "imap1": "imap1!imap://username:password@imap.example.com:993/!0!5000",
    "imap2": "imap2!imap://2024Reseau:SwinnenReseau@imap-relay.gmail.com:993/!0!5000",
    "imap3": "imap3!imap://reseau2024:SwinnenReseau@imap-mail.outlook.com:993/!0!5000"
```


## Dépendances

- Grammar (déjà dans le projet)
- Jackson Core :  com.fasterxml.jackson.core:jackson-databind:2.16.1


## Exécution

Pour lancer le projet :

```bash
  ./gradlew run
```

Lors du lancement le monitor va vous fournir une adresse IP et un port, c'est ceux-ci qu'il faut donner au client avec de fonctionner correctement.
