
---

# Probe IMAP
## <ins>Prérequis</ins>

Avant de lancer la Probe IMAP, assurez-vous que les éléments suivants sont disponibles sur votre système :

- [Java](https:/jdk.java.net/21/)       : version 21.0.2
- [Gradle](https:/gradle.org/install/)  : version 8.3 **(normalement préinstallé sur le projet)**

Vous pouvez vérifier l'installation de Java et Gradle en exécutant ces commandes dans votre terminal :

```bash
java -version
gradle -v
```

## <ins>Instructions d'installation</ins>

### Étape 1 : Cloner le dépôt Git

Clonez le dépôt Git de la Probe IMAP en utilisant la commande suivante :

```bash
git clone https://github.com/SxYxuse/ProbeImap.git
```

### Étape 2 : Accéder au répertoire du projet

Accédez au répertoire du projet en utilisant la commande suivante :

```bash
cd ProbeImap
```

### Étape 3 : Compiler et exécuter le programme

Compilez et exécutez le programme en utilisant Gradle :

```bash
./gradlew run --args='src/main/resources/configProbes.json'
```

## <ins>Utilisation</ins>

Cette probe teste des adresses mail outlook.be en utilisant le protocole IMAP. Elle vérifie la validité de l'adresse mail et son accessibilité dans les délais impartis.

Voici quelques adresses mail valides et invalides pour tester la probe :

- `"imap1": "imap1!imap://username:password@imap.example.com:993/!0!5000"` - renvoie "DOWN"
- `"imap5": "imap5!imap://username:password@imap-mail.outlook.com:993/!0!5000"` - renvoie "DOWN"
- `"imap2": "imap2!imap://reseau2024:SwinnenReseau@imap-mail.outlook.com:993/!0!10000"` - renvoie "OK"
- `"imap4": "imap4!imap://reseau2024:SwinnenReseau@imap-mail.outlook.com:993/!5000!10000"` - renvoie "ALARM" (le délai de connexion n'est pas entre 5-10 secondes)

Le port utilisé est toujours 993 (sécurisé).

## <ins>Version Java</ins>

La version Java utilisée est la 21.0.2.

## <ins>Dépendances</ins>

Les dépendances utilisées sont :

- JUnit Jupiter 5.9.1
- JSON 20231013
- SLF4J 1.7.32
- Java Mail (javax.mail.jar inclus dans le projet)

## <ins>Fichier de Configuration</ins>

Le fichier `configProbes.json` est utilisé pour configurer la Probe IMAP. Il contient les informations suivantes :

```json
{
  "protocol": "imap",
  "multicastAddress": "224.0.0.254",
  "multicastPort": 60202,
  "multicastInterface": "wireless_32768",
  "multicastDelay": 90,
  "unicastPort": 60003,
  "aesKey": "EPCtxxGqG1HUvD1LWaAbjLp+iU57QoKtcwn/yX8yM0g="
}
```

Assurez-vous de remplacer les valeurs par celles appropriées à votre environnement avant de lancer la Probe IMAP. (notamment l'interface multicast)

---
