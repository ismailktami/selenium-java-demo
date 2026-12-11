# language: fr
Fonctionnalité: Parcours d'achat complet
  En tant que client connecté
  Je veux rechercher des produits, les payer et suivre ma commande
  Afin de finaliser mon achat de bout en bout

  @smoke @regression @parcours
  Scénario: De la connexion à la déconnexion, en passant par le paiement
    Étant donné que je suis connecté en tant qu'"alice"
    Alors le nom affiché est "Alice Martin"
    Lorsque je recherche "livre" dans le catalogue
    Et j'ajoute le produit "Livre Selenium en pratique" au panier
    Et j'ajoute le produit "Livre Tests E2E sans stress" au panier
    Et je vais au panier
    Alors le panier contient 2 ligne(s)
    Et le total du panier est de 6350 centimes
    Lorsque je passe la commande
    Et je renseigne les coordonnées du client "alice"
    Et je renseigne la carte bancaire acceptée
    Et je paie la commande
    Alors le titre de confirmation est "Merci pour votre commande !"
    Et le numéro de commande respecte le format "CMD-\d{6}"
    Et le total de la commande confirmée est de 6350 centimes
    Lorsque je consulte mes commandes
    Alors le numéro de commande figure dans l'historique
    Et le badge du panier affiche 0 article(s)
    Lorsque je me déconnecte
    Alors le message d'information affiché est "Vous avez été déconnecté."

  @regression @parcours
  Scénario: Valider un formulaire de paiement vide signale tous les champs obligatoires
    Étant donné que je suis connecté en tant qu'"alice"
    Lorsque j'ajoute le produit "Souris ergonomique" au panier
    Et je vais au panier
    Et je passe la commande
    Et je valide le formulaire de paiement sans le remplir
    Alors le formulaire de paiement contient 9 champ(s) en erreur
    Et le résumé des erreurs est "Le formulaire contient 9 erreurs."
    Et l'erreur du champ "email" est "Ce champ est obligatoire."
