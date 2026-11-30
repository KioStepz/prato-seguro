# language: pt
Funcionalidade: Encontrar restaurantes seguros
  Como pessoa com restrição alimentar
  Quero ver só os restaurantes que têm algo seguro para mim
  Para não perder tempo com lugares onde não posso comer

  Cenário: Restaurante sem nenhum prato seguro não aparece
    Dado que eu tenho "doença celíaca"
    E existe o restaurante "Padaria" com os pratos:
      | prato       | contém |
      | Pão francês | glúten |
    E existe o restaurante "Cantina" com os pratos:
      | prato  | contém |
      | Nhoque |        |
    Quando eu busco restaurantes
    Então vejo apenas os restaurantes "Cantina"

  Cenário: Quem tem mais pratos seguros aparece primeiro
    Dado que eu tenho "intolerância à lactose"
    E existe o restaurante "Bistrô" com os pratos:
      | prato  | contém  |
      | Salada |         |
      | Risoto | lactose |
    E existe o restaurante "Raiz" com os pratos:
      | prato | contém |
      | Bowl  |        |
      | Sopa  |        |
    Quando eu busco restaurantes
    Então vejo apenas os restaurantes "Raiz, Bistrô"
