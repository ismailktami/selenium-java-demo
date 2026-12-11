# language: fr
Fonctionnalité: Connexion et déconnexion
  En tant qu'utilisateur de ShopLab
  Je veux me connecter avec mes identifiants
  Afin d'accéder au catalogue et de passer des commandes

  Contexte:
    Étant donné que je suis sur la page de connexion de ShopLab

  @smoke @connexion
  Scénario: Un utilisateur valide se connecte puis se déconnecte
    Lorsque je me connecte avec l'identifiant "alice" et le mot de passe "Selenium2026!"
    Alors je suis redirigé vers le catalogue
    Et le nom affiché est "Alice Martin"
    Lorsque je me déconnecte
    Alors le message d'information affiché est "Vous avez été déconnecté."

  @connexion
  Scénario: Un mauvais mot de passe affiche une erreur
    Lorsque je tente de me connecter avec l'identifiant "alice" et le mot de passe "mauvais-mot-de-passe"
    Alors le message d'erreur affiché est "Identifiant ou mot de passe incorrect."
    Et je reste sur la page de connexion

  @connexion
  Scénario: Un compte verrouillé ne peut pas se connecter
    Lorsque je tente de me connecter avec l'identifiant "charlie.bloque" et le mot de passe "Selenium2026!"
    Alors le message d'erreur affiché est "Ce compte est verrouillé. Contactez le support."

  @connexion
  Scénario: Un identifiant vide est signalé
    Lorsque je tente de me connecter avec l'identifiant "" et le mot de passe "Selenium2026!"
    Alors le message d'erreur affiché est "L'identifiant est obligatoire."
