# Client

## Prérequis
Avant de lancer le client, assurez-vous que le moniteur est démarré. Sinon, aucune connexion ne sera établie et le programme s'arrêtera. L'adresse à utiliser au début du programme est `Nougat.labo24.swilabus.com:60001`.

## Compilation et Exécution
**Pour une exécution simplifiée, le projet peut être exécuté simplement en exécutant le fichier `.exe` qui se trouve à la racine du projet.**

Sinon, les commandes de compilation et d'exécution sont respectivement `cargo build` et `cargo run` sans aucun argument.

## Version
La version de `rustc` utilisée est la 1.76.0.

## Dépendances
### Dépendances du Projet
- `lazy_static = "1.4.0"`
- `regex = "1.10.3"`
- `threadpool = "1.8.1"`

### Dépendances pour TLS
- `tokio-rustls = "0.26.0"`
- `webpki = "0.22.4"`
- `rustls = "0.23.4"`
- `tokio = { version = "1", features = ["full"]}`

Ces dépendances peuvent ne pas être disponibles sur Windows, auquel cas vous devrez installer les extensions suivantes :
- [CMake](https://cmake.org/download/)
- [LLVM-17.0.6-win64.exe](https://github.com/llvm/llvm-project/releases/tag/llvmorg-17.0.6#:~:text=LLVM%2D17.0.6%2Dwin64.exe)
- [NASM 2.16.01 for Windows 64-bit](https://www.nasm.us/pub/nasm/releasebuilds/2.16.01/win64/)

(Note : Un membre du groupe utilisant Linux n'a pas eu besoin d'installer ces extensions.)

## Hôtes
Ajoutez la ligne `'ipAdresseMonitor nougat.labo24.swilabus.com'` à votre fichier hosts.

## Utilisation du Projet
Choisissez l'une des options suivantes dans le menu :

1. **Ajouter un Service :** Pour ajouter un service, utilisez le format suivant :
   ```
   "id!protocol://(username)(:password#authentication@)host(:Port)/(object Oid)!borneInf!borneSup"
   ```
   Par exemple :
   - `snmp1!snmp://superswila:TeamG0D$wila#iLikeGodSWILA2024@v3.swi.la:6161/1.3.6.1.4.1.2021.4.11.0!10000!99999999`
   - `http1!https://www.swilabus.com/!200!1500`
   - `imap2!imap://reseau2024:SwinnenReseau@imap-mail.outlook.com:993/!0!10000`

2. **Actualiser :** Affiche l'état de tous les services ajoutés.

3. **Déconnexion et Quitter :** Met fin à la connexion du client et quitte le programme.

La version exécutable se trouve dans le dossier `target/release`.
