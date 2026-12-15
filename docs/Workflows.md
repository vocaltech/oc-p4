# Notes d'implémentation du workflow
## Exigences du DAT
### Cycle de vie d'une demande
Reprenons le cycle de vie d'une demande tel que défini dans le DAT.

**Transition nominale** : `Reçue` → `En qualification` → `Devis envoyé` → `Planifiée` → `Terminée` (état terminal)

**Transition alternative** : depuis `En qualification` ou `Devis envoyé` → `Refusée` (état terminal).

### Règles de gestion
>**RG3** : seules les transitions de statut prévues par le workflow sont autorisées.

**Verrouillage** : Aucun retour en arrière ni saut d'étape n'est autorisé.<br>
Par exemple pour planifier un chantier, l'étape `Devis envoyé` est un passage obligé.

Enfin, les projets ayant les états `Terminée` et `Refusée` ne sont plus **MODIFIABLES**

### Diagramme d'états
Le diagramme d'états ci-dessous illustre le cycle de vie d'une demande.

![ProjectStatus_StateDiag](images/ProjectStatus_StateDiag_75.png)

### Implémentation de `ProjectStatus`

Avant d'implémenter `ProjectStatus`, on écrit tout d'abord les tests dans `ProjectStatusTests.java` pour rester dans un process de développement agile.<br>
C'est le principe du **Test-Driven Development** : il s'agit de faire passer les tests au vert après implémentation (initialement en rouge).



```
public enum ProjectStatus {
    RECEIVED, // ordinal: 0
    QUALIFIED, // ordinal: 1
    QUOTATION_SENT, // ordinal: 2
    PLANNED, // ordinal: 3
    COMPLETED, // ordinal: 4
    REJECTED; // keep as the last state to avoid broken sequence for 'COMPLETED'

    public boolean hasNext(ProjectStatus next) {
        if (next == null)
            return false;

        if (this == COMPLETED || this == REJECTED)
            return false;

        if (next == REJECTED)
            return this == QUALIFIED || this == QUOTATION_SENT;

        if (next == this)
            return true;

        return next.ordinal() == this.ordinal() + 1;
    }

    public List<ProjectStatus> getAllowedNextStatuses() {
        if (this == COMPLETED || this == REJECTED)
            return List.of();

        return java.util.Arrays.stream(values())
                .filter(s -> hasNext(s))
                .toList();
    }
}
```

### Stockage de ProjectStatus en DB
Nous avons 2 options pour le stockage de `ProjectStatus` en DB:
- stockage sous forme ordinale (0, 1, 2...), par défault 
- stockage sous forme littérale (RECEIVED, QUALIFIED, ...)

Pour le stockage sous forme ordinale, l'attribut `status` est annoté `@Enumerated` dans le modèle `Project.java`.<br>
Pour le stockage sous forme littérale, il est annoté `@Enumerated(EnumType.STRING)`


Nous retenons la solution de stockage sous **forme littérale**.

Avantages:
- DB plus lisible: on stocke `RECEIVED` au lieu de `0`
- Permet d'ajouter des états intermédiaires

Inconvénients:
- Espace de stockage DB utilisé plus important

Calculons l'espace disque utilisé pour **1 Million de lignes** avec SQLite:<br>
Stockage ordinal: 8-bit signed (-128 to 127) -> occupe **2 bytes** d'espace disque par ligne - soit un total de **2 MB**<br>
Stockage littéral: par exemple pour `QUOTATION_SENT`, l'espace disque utilisé est de **15 bytes** par ligne (1 header byte + 14 payload bytes pour UTF-8 encoding par défaut) - soit un total de **15 MB**<br>

La **différence totale pour 1 Million de lignes: 13 MB**, ce qui est quasiment négligeable, au regard des avantages apportés.

### Pourquoi `ORDINAL` est-il un anti-pattern dans JPA ?
Les bonnes pratiques de JPA recommendent d'éviter `EnumType.ORDINAL` pour 2 raisons:
- **Corruption silencieuse des données**: Si un futur développeur ajoute un nouveau statut au milieu de l'énumération (e.g., QUOTE_ACCEPTED avant PLANNED), tous les projets PLANNED deviendront QUOTE_ACCEPTED dans la DB, et chaque projet COMPLETED deviendra PLANNED.
- **Requêtes SQL et logs peu lisibles**: Toute personne qui interroge ou débogue la DB verra `WHERE status = 2` au lieu de `WHERE status = 'QUOTATION_SENT'`.






