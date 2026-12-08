# trkr2024 — tr:kr™ Monitoring Distribué

**trkr2024** regroupe l'ensemble des composants du projet **tr:kr™ (Monitoring distribué)** réalisé dans le cadre du laboratoire Réseau et sécurité (UE21 — HELMo, 2024).

L'objectif du système est de superviser à distance des services réseau et applicatifs (**HTTPS**, **SNMPv2/SNMPv3**, et **IMAP** en extension) à l'aide de sondes distribuées (*probes*), d'un concentrateur central multithreadé (*Monitor Daemon*) et d'un client en ligne de commande sécurisé.

> **Lancement détaillé :** chaque sous-projet possède son propre `README.md` avec ses prérequis, son fichier de configuration et ses commandes exactes d'exécution. Référez-vous directement aux README de chaque module ci-dessous.

---

## Structure du dépôt

| Dossier | Rôle | Technologie | Documentation |
| :--- | :--- | :--- | :--- |
| `Monitor/` | Concentrateur central (*Monitor Daemon*) reliant les sondes et les clients | Java 21 / Gradle | [Monitor/README.md](Monitor/README.md) |
| `ProbeHttps/` | Sonde de supervision HTTP/HTTPS (code retour & temps de réponse RTT) | C# / .NET 6 | [ProbeHttps/README.md](ProbeHttps/README.md) |
| `ProbeSnmp/` | Sonde de supervision SNMPv2 & SNMPv3 (CPU, mémoire, OID) | Java 21 / Gradle | [ProbeSnmp/README.md](ProbeSnmp/README.md) |
| `ProbeImap/` | Sonde d'extension IMAP (port 993, accessibilité & latence) | Java 21 / Gradle | [ProbeImap/README.md](ProbeImap/README.md) |
| `client/` | Client CLI permettant de consulter les états et d'ajouter des services | Rust 1.76 (Tokio / Rustls) | [client/README.md](client/README.md) |
| `Grammar/` | Librairie partagée d'analyse syntaxique (regex ABNF) et de construction de messages | Java / Gradle | [Grammar/README.md](Grammar/README.md) |

---

## Fonctionnement général

```text
  [ Services externes : HTTPS / SNMP / IMAP ]
                      ▲
                      │  Protocoles applicatifs standards
                      ▼
  [ ProbeHttps ]  [ ProbeSnmp ]  [ ProbeImap ]
         │              │              │
         │  1. Multicast UDP (224.0.0.254) : PROBE / DATA
         │  2. TCP Unicast chiffré AES-256-GCM (SETUP / STATUSOF / STATUS)
         ▼              ▼              ▼
             [   Monitor Daemon   ]
                      ▲
                      │  TCP (+ TLS) : LISTMON / REQUEST / NEWMON
                      ▼
                  [ client ]
```

1. **Découverte & notifications (Multicast UDP)** : chaque sonde s'annonce régulièrement en multicast (`PROBE <protocol> <port>` toutes les 90 s) et notifie le `Monitor` lorsqu'une mise à jour d'état est disponible (`DATA <protocol> <port>`).
2. **Échanges Monitor ↔ Sondes (TCP + AES-256-GCM)** : à l'initiative du `Monitor`, celui-ci envoie aux sondes la liste des services à superviser (`SETUP`) et récupère les états (`STATUSOF` → `STATUS`), le tout chiffré en **AES-256-GCM** avec une clé partagée.
3. **Échanges Clients ↔ Monitor (TCP + TLS)** : le client se connecte au `Monitor` (avec support TLS) pour lister les services (`LISTMON` → `MON`), consulter un état (`REQUEST` → `RESPOND` : `OK`, `ALARM`, `DOWN`, `UNKNOWN`) ou ajouter un nouveau service à superviser via une URL augmentée (`NEWMON`).
4. **Analyse syntaxique (`Grammar`)** : tous les messages du protocole sont validés et découpés à l'aide d'expressions régulières conformes à la grammaire ABNF du projet.

---

## Dans quel ordre lancer les composants ?

1. **`Grammar/` (rien à lancer)**  
   Le `.jar` compilé est déjà embarqué dans les dossiers `libs/` des projets Java (`Monitor`, `ProbeSnmp`, `ProbeImap`). Voir [Grammar/README.md](Grammar/README.md) uniquement si vous souhaitez le recompiler.
2. **Démarrer `Monitor/` en premier**  
   Le *Monitor Daemon* doit être actif avant les sondes et le client afin d'écouter le multicast et d'ouvrir le port client. Voir [Monitor/README.md](Monitor/README.md).
3. **Démarrer les sondes (`ProbeHttps/`, `ProbeSnmp/`, `ProbeImap/`)**  
   Pensez à adapter l'interface réseau multicast et à vérifier que la clé `aesKey` correspond à celle du `Monitor` dans chaque fichier de configuration JSON. Voir [ProbeHttps/README.md](ProbeHttps/README.md), [ProbeSnmp/README.md](ProbeSnmp/README.md) et [ProbeImap/README.md](ProbeImap/README.md).
4. **Démarrer `client/` en dernier**  
   Une fois le `Monitor` en ligne (et les sondes annoncées), lancez le client pour interroger les états ou ajouter des services. Voir [client/README.md](client/README.md).
