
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
Exemple d'url pour les services :
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>États et URLs</title>
<style>
    .container {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        font-family: Arial, sans-serif;
    }
    .state {
        flex: 0 0 50px;
    }
    .url {
        flex: 1;
        margin-left: 25px;
    }
</style>
</head>
<body>

<div class="container">
<div class="state">
    <p><strong>OK</strong></p>
    <p><strong>OK</strong></p>
    <p><strong>ALERT</strong></p>
    <p><strong>ALERT</strong></p>
    <p><strong>DOWN</strong></p>
    <p><strong>DOWN</strong></p>
    <p><strong>OK</strong></p>
    <p><strong>OK</strong></p>
    <p><strong>OK</strong></p>
    <p><strong>OK</strong></p>
    <p><strong>ALERT</strong></p>
    <p><strong>ALERT</strong></p>
    <p><strong>ALERT</strong></p>
    <p><strong>ALERT</strong></p>
    <p><strong>DOWN</strong></p>
    <p><strong>DOWN</strong></p>
    <p><strong>OK</strong></p>
    <p><strong>ALERT</strong></p>
    <p><strong>ALERT</strong></p>
    <p><strong>DOWN</strong></p>
</div>
<div class="url">
    <p style="color: yellow;">"snmp1": "snmp1!snmp://superswila:TeamG0D$wila#iLikeGodSWILA2024@v3.swi.la:6161/1.3.6.1.4.1.2021.4.11.0!10000!99999999"</p>
    <p style="color: yellow;">"snmp2": "snmp2!snmp://1amMemb3r0fTe4mSWILA@trkr.swilabus.com:161/1.3.6.1.4.1.2021.11.11.0!10!99999999"</p>
    <p style="color: yellow;">"snmp3": "snmp3!snmp://superswila:TeamG0D$wila#iLikeGodSWILA2024@v3.swi.la:6161/1.3.6.1.4.1.2021.4.11.0!15000!20000"</p>
    <p style="color: yellow;">"snmp4": "snmp4!snmp://1amMemb3r0fTe4mSWILA@trkr.swilabus.com:161/1.3.6.1.4.1.2021.11.11.0!10!15"</p>
    <p style="color: yellow;">"snmp5": "snmp5!snmp://nonExistantSnmpUrl@trkr.swilabus.com:161/1.3.6.1.4.1.2021.11.11.0!10!99999999"</p>
    <p style="color: yellow;">"snmp6": "snmp6!snmp://superswila:nonExistantSnmpUrlV2@v3.swi.la:6161/1.3.6.1.4.1.2021.4.11.0!10000!99999999"</p>
    <p style="color: red;">"http1": "http1!https://www.swilabus.com/!0!1500"</p>
    <p style="color: red;">"http2": "http2!https://www.swilabus.be/!0!2000"</p>
    <p style="color: red;">"http3": "http3!https://www.swilabus.com/trkr1!0!1700"</p>
    <p style="color: red;">"http4": "http4!https://www.swilabus.com/trkr2!0!1800"</p>
    <p style="color: red;">"http5": "http5!https://www.swilabus.com/trkr2!0!1800"</p>
    <p style="color: red;">"http6": "http6!https://www.swilabus.com/!0!1500"</p>
    <p style="color: red;">"http7": "http7!https://www.swilabus.com/trkr2!0!600"</p>
    <p style="color: red;">"http8": "http8!https://www.swilabus.com/!0!300"</p>
    <p style="color: red;">"http9": "http9!https://www.nonextistant.no/!200!1500"</p>
    <p style="color: red;">"http10": "http10!https://www.nonextistant.no/!200!1500"</p>
    <p style="color: #77B5FE;">"imap2": "imap2!imap://reseau2024:SwinnenReseau@imap-mail.outlook.com:993/!0!10000"</p>
    <p style="color: #77B5FE;">"imap4": "imap4!imap://reseau2024:SwinnenReseau@imap-mail.outlook.com:993/!0!1000"</p>
    <p style="color: #77B5FE;">"imap6": "imap6!imap://reseau2024:SwinnenReseau@imap-mail.outlook.com:993/!0!100"</p>
    <p style="color: #77B5FE;">"imap5": "imap5!imap://reseavsdQSdu2024:SwinnevsnReqseau@imap-mail.outlook.com:993/!0!10000"</p>
</div>
</div>
</body>
</html>



## Dépendances

- Grammar (déjà dans le projet)
- Jackson Core :  com.fasterxml.jackson.core:jackson-databind:2.16.1


## Exécution

Pour lancer le projet :

```bash
  ./gradlew run
```

Lors du lancement du Monitor Daemon, celui-ci vous fournira une adresse IP et un port. Vous devrez transmettre ces informations au client afin de permettre la communication entre eux (voir ReadMe du client pour plus de détail).
