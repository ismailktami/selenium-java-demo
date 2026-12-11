# language: fr
Fonctionnalité: Catalogue
  En tant que client connecté
  Je veux rechercher, filtrer et trier les produits du catalogue
  Afin de retrouver facilement ce que je cherche

  Contexte:
    Étant donné que je suis connecté en tant qu'"alice"

  @catalogue
  Scénario: Le catalogue se charge en asynchrone puis « Voir plus » ajoute des produits
    Alors le catalogue affiche 8 produit(s)
    Et le compteur de résultats affiche "12 produits"
    Lorsque j'affiche plus de produits dans le catalogue
    Alors le catalogue affiche 12 produit(s)
    Et le produit en 12e position est "Lampe de bureau LED"

  @catalogue
  Scénario: La recherche n'affiche que les produits correspondants
    Lorsque je recherche "casque" dans le catalogue
    Alors le compteur de résultats affiche "1 produit"
    Et le catalogue affiche 1 produit(s)
    Et le produit "Casque audio sans fil" est affiché

  @catalogue
  Scénario: Une recherche sans résultat affiche un message explicite
    Lorsque je recherche "licorne" dans le catalogue
    Alors le message « aucun résultat » est "Aucun produit ne correspond à « licorne »."
    Et le catalogue affiche 0 produit(s)

  @catalogue
  Scénario: Filtrer par catégorie puis trier par prix décroissant
    Lorsque je filtre le catalogue par la catégorie "Bureau"
    Alors le compteur de résultats affiche "5 produits"
    Lorsque je trie le catalogue par "Prix décroissant"
    Alors les prix des produits affichés sont, en centimes : "24900, 8990, 6400, 4990, 3990"
