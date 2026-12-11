# language: fr
Fonctionnalité: Panier
  En tant que client connecté
  Je veux ajouter des produits à mon panier et gérer son contenu
  Afin de préparer ma commande

  Contexte:
    Étant donné que je suis connecté en tant qu'"alice"

  @smoke @panier
  Scénario: Ajouter deux produits met à jour le panier
    Lorsque j'ajoute le produit "Mug du testeur" au panier
    Alors la dernière notification contient "Mug du testeur"
    Lorsque j'ajoute le produit "Casque audio sans fil" au panier
    Alors le badge du panier affiche 2 article(s)
    Lorsque je vais au panier
    Alors le panier contient 2 ligne(s)
    Et le sous-total du panier est de 14390 centimes
    Et les frais de livraison sont de 0 centimes
    Et le total du panier est de 14390 centimes
    Et le total affiché du panier est "143,90 €"

  @panier
  Scénario: La livraison devient offerte à partir de 50 euros
    Lorsque j'ajoute le produit "Mug du testeur" au panier
    Et je vais au panier
    Et j'augmente la quantité de "Mug du testeur" 2 fois
    Alors la quantité de "Mug du testeur" est 3

    # La 4e unité fait passer le sous-total au-dessus de 50 € : la livraison redevient offerte.
    Et le sous-total du panier est de 4470 centimes
    Et les frais de livraison sont de 490 centimes
    Et le total du panier est de 4960 centimes
    Lorsque j'augmente la quantité de "Mug du testeur" 1 fois
    Alors les frais de livraison sont de 0 centimes
    Et le total du panier est de 5960 centimes

  @panier
  Scénario: Les codes promo sont vérifiés
    Lorsque j'ajoute le produit "Casque audio sans fil" au panier
    Et je vais au panier
    Et j'applique le code promo "NOEL2026"
    Alors le message du code promo est "Code promo invalide ou expiré."
    Et le total du panier est de 12900 centimes
    Lorsque j'applique le code promo "SELENIUM10"
    Alors le message du code promo est "Code SELENIUM10 appliqué : -10 % sur vos articles."
    Et la remise du panier est de 1290 centimes
    Et le total du panier est de 11610 centimes

  @panier
  Scénario: Vider le panier demande une confirmation
    Lorsque j'ajoute le produit "Mug du testeur" au panier
    Et j'ajoute le produit "Souris ergonomique" au panier
    Et je vais au panier
    Et j'annule le vidage du panier
    Alors le dernier message d'alerte est "Voulez-vous vraiment vider votre panier ?"
    Et le panier contient 2 ligne(s)
    Lorsque je vide le panier
    Alors le panier est vide
    Et le badge du panier affiche 0 article(s)

  @panier
  Scénario: Un produit en rupture de stock ne peut pas être ajouté
    Lorsque j'affiche plus de produits dans le catalogue
    Alors le catalogue affiche 12 produit(s)
    Et le produit "Lampe de bureau LED" est en rupture de stock
