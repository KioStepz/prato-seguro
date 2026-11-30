# language: pt
Funcionalidade: Saber se um prato é seguro para a minha restrição
  Como pessoa com restrição alimentar
  Quero ver se cada prato do cardápio é seguro para mim
  Para comer fora sem risco de passar mal

  Cenário: Celíaco vê prato com glúten como inseguro
    Dado que eu tenho "doença celíaca"
    E o restaurante informou que o prato "Lasanha" contém "glúten"
    Quando eu consulto o prato
    Então o app mostra o prato como "inseguro"
    E explica o motivo "Contém glúten"

  Cenário: Prato sem informação do restaurante nunca aparece como seguro
    Dado que eu tenho "alergia a frutos do mar"
    E o restaurante não informou os alérgenos do prato "Prato do dia"
    Quando eu consulto o prato
    Então o app mostra o prato como "sem informação"

  Esquema do Cenário: Traços (contaminação cruzada) dependem da gravidade da restrição
    Dado que eu tenho "<restrição>"
    E o restaurante informou que o prato "Salada" pode conter traços de "<alérgeno>"
    Quando eu consulto o prato
    Então o app mostra o prato como "<resultado>"

    Exemplos:
      | restrição                | alérgeno   | resultado |
      | doença celíaca           | glúten     | inseguro  |
      | alergia a frutos do mar  | crustáceos | inseguro  |
      | intolerância à lactose   | lactose    | atenção   |

  Cenário: Informação antiga pede atenção mesmo sem alérgenos
    Dado que eu tenho "doença celíaca"
    E o restaurante verificou o prato "Arroz" há 200 dias sem alérgenos
    Quando eu consulto o prato
    Então o app mostra o prato como "atenção"
