# Étude comparative des hébergeurs gratuits

## Critères évalués

| Critère | Render | Railway |
|---------|--------|---------|
| **Facilité d'utilisation** | ⭐⭐⭐⭐⭐ Interface claire, déploiement en 3 clics depuis GitHub | ⭐⭐⭐⭐ Interface moderne mais légèrement plus technique |
| **Intégration GitHub** | ✅ Déploiement automatique sur push, sélection de branche | ✅ Déploiement automatique sur push, sélection de branche |
| **Support Spring Boot** | ✅ Via Docker (Dockerfile détecté automatiquement) | ✅ Via Docker ou Nixpacks (détection automatique du pom.xml) |
| **Support MySQL** | ✅ Service MySQL/PostgreSQL intégré (gratuit limité) | ✅ Plugin MySQL/PostgreSQL natif, très simple à connecter |
| **Version gratuite** | 750h/mois (un service), mise en veille après 15 min d'inactivité | 5 $ de crédit/mois (~500h), pas de mise en veille |
| **Variables d'environnement** | ✅ Dashboard + fichier `render.yaml` dans le dépôt | ✅ Dashboard + fichier `railway.toml` ou variables directes |
| **Logs en temps réel** | ✅ Disponibles dans le dashboard | ✅ Disponibles dans le dashboard |
| **Domaine personnalisé** | ✅ Gratuit (.onrender.com) | ✅ Gratuit (.railway.app) |
| **Redémarrage à froid** | ❌ ~30 secondes (mise en veille sur plan gratuit) | ✅ Pas de mise en veille |

## Détail des limitations gratuites

### Render (plan Free)
- 750 heures de calcul par mois (suffisant pour un service unique actif en continu)
- Le service se met **en veille** après 15 minutes d'inactivité → première requête lente (~30 s)
- Base de données PostgreSQL gratuite : 256 Mo, expire après 90 jours
- MySQL non disponible en natif sur le plan gratuit → utiliser PostgreSQL ou un service externe

### Railway (plan Trial)
- **5 $ de crédit offert** à l'inscription (~500 heures de fonctionnement)
- Après épuisement du crédit, l'application s'arrête (nécessite un plan payant)
- Pas de mise en veille : l'application reste active tant qu'il reste du crédit
- MySQL disponible comme plugin natif, très simple à configurer

## Choix retenu : **Render**

**Justification :**

1. **Gratuité durable** : Render offre 750h/mois sans limite de temps sur le plan free, alors que Railway épuise son crédit de 5 $ en quelques semaines pour une application active en permanence.

2. **Intégration `render.yaml`** : le fichier de configuration est versionné dans le dépôt Git — l'infrastructure est déclarée comme du code (*Infrastructure as Code*), ce qui est une bonne pratique pédagogique.

3. **Déploiement Docker natif** : Render détecte et utilise automatiquement le `Dockerfile` du projet, ce qui garantit que l'environnement de production est identique à celui de développement local.

4. **Simplicité** : connexion GitHub en un clic, sélection de la branche `main`, variables d'environnement gérées dans le dashboard — aucune configuration complexe.

**Inconvénient accepté** : la mise en veille après 15 min d'inactivité. Dans un contexte de TP de démonstration, ce délai est tolérable (la première requête réveille l'application).

## Guide de déploiement sur Render

```
1. Pousser le code sur GitHub (branche main)
   git remote add origin https://github.com/<utilisateur>/<repo>.git
   git push -u origin main
   git push -u origin dev

2. Sur render.com :
   - New → Blueprint → connecter le dépôt GitHub
   - Render lit render.yaml et configure automatiquement le service

3. Variables d'environnement à définir dans le dashboard Render :
   DB_URL      = jdbc:mysql://<host>:<port>/<db>?useSSL=true&serverTimezone=UTC
   DB_USERNAME = <user>
   DB_PASSWORD = <password>
   SPRING_PROFILES_ACTIVE = prod

4. Déploiement automatique : chaque push sur main déclenche un nouveau build.
```

## Workflow Git recommandé

```
# Développement quotidien sur la branche dev
git checkout dev
# ... modifications ...
git add .
git commit -m "feat: description de la fonctionnalité"
git push origin dev

# Une fois la fonctionnalité validée → fusion vers main (déclenche le déploiement)
git checkout main
git merge dev
git push origin main   # → Render démarre automatiquement un nouveau déploiement
git checkout dev       # retour sur dev pour la suite
```
