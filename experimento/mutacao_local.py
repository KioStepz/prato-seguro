#!/usr/bin/env python3
"""
Mutador local, independente de rede, para o pacote crítico br.com.pratoseguro.domain.

Gera mutantes com operadores equivalentes aos do PIT (grupo STRONGER):
  - fronteira condicional   (>  -> >=, <  -> <=, ...)
  - negação de condicional  (== -> !=, remove "!")
  - troca de operador lógico (|| <-> &&)
  - remoção de condicional  (if (c) -> if (true) / if (false))
  - troca de valor de retorno (Verdict.X -> outro veredito)
  - constante               (180 -> 181)
  - remoção de chamada      (.reversed(), .thenComparing(...))

Para cada mutante: copia o projeto, aplica a mutação, compila e roda a suíte de domínio.
  morto      = algum teste falhou
  sobrevivente = todos os testes passaram (a suíte não percebeu a mudança)
  inválido   = não compila (descartado, como no PIT)

Uso: python3 experimento/mutacao_local.py <dir_projeto> <comando_de_teste> [saida.csv]
O comando de teste recebe o diretório do projeto mutado como argumento e deve sair com
código 0 se todos os testes passarem, 1 se algum falhar e 2 se não compilar.

O número oficial do experimento é o do PIT no CI (mvn pitest). Este script serve como
linha de base reproduzível sem Maven Central e como validação cruzada.
"""
import csv
import os
import re
import shutil
import subprocess
import sys
import tempfile

ALVOS = ["SafetyEvaluator.java", "UserProfile.java", "RestaurantFinder.java", "Dish.java", "GeoPoint.java", "DietSupport.java", "DietDeclaration.java"]
PACOTE = "src/main/java/br/com/pratoseguro/domain"

OPERADORES = [
    ("fronteira", " > ", " >= "), ("fronteira", " >= ", " > "),
    ("fronteira", " < ", " <= "), ("fronteira", " <= ", " < "),
    ("negacao", " == ", " != "), ("negacao", " != ", " == "),
    ("negacao", "(!", "("), ("negacao", "|| !", "|| "),
    ("logico", " || ", " && "), ("logico", " && ", " || "),
    ("retorno", "Verdict.SEGURO", "Verdict.ATENCAO"),
    ("retorno", "Verdict.ATENCAO", "Verdict.SEGURO"),
    ("retorno", "Verdict.INSEGURO", "Verdict.ATENCAO"),
    ("retorno", "Verdict.DESCONHECIDO", "Verdict.SEGURO"),
    ("retorno", "Severity.SEVERA ?", "Severity.LEVE ?"),
    ("constante", "= 180;", "= 181;"),
    ("remocao_chamada", ".reversed()", ""),
]
RE_IF = re.compile(r"\bif \((.*)\) \{\s*$")
RE_THEN = re.compile(r"\.thenComparing\((?:[^()]|\(\))*\)")


def linha_mutavel(linha):
    s = linha.strip()
    return s and not s.startswith(("import", "package", "//", "*", "/*", "@"))


def gerar_mutantes(texto):
    linhas = texto.split("\n")
    for i, linha in enumerate(linhas):
        if not linha_mutavel(linha):
            continue
        for tipo, de, para in OPERADORES:
            inicio = 0
            while (pos := linha.find(de, inicio)) != -1:
                if not (de == " > " and "->" in linha[pos - 1:pos + 2]):
                    nova = linha[:pos] + para + linha[pos + len(de):]
                    yield tipo, i + 1, f"'{de.strip()}' -> '{para.strip()}'", "\n".join(linhas[:i] + [nova] + linhas[i + 1:])
                inicio = pos + len(de)
        m = RE_IF.search(linha)
        if m:
            for forcado in ("true", "false"):
                nova = linha[:m.start(1)] + forcado + linha[m.end(1):]
                yield "remocao_condicional", i + 1, f"if (...) -> if ({forcado})", "\n".join(linhas[:i] + [nova] + linhas[i + 1:])
        if RE_THEN.search(linha):
            nova = RE_THEN.sub("", linha)
            yield "remocao_chamada", i + 1, "remove thenComparing(nome)", "\n".join(linhas[:i] + [nova] + linhas[i + 1:])


def main():
    projeto, comando = os.path.abspath(sys.argv[1]), sys.argv[2]
    saida = sys.argv[3] if len(sys.argv) > 3 else None
    linhas_csv, mortos, vivos, invalidos = [], 0, 0, 0
    for alvo in ALVOS:
        caminho = os.path.join(projeto, PACOTE, alvo)
        original = open(caminho, encoding="utf-8").read()
        for tipo, num, descricao, mutado in gerar_mutantes(original):
            tmp = tempfile.mkdtemp()
            try:
                shutil.copytree(os.path.join(projeto, "src"), os.path.join(tmp, "src"))
                with open(os.path.join(tmp, PACOTE, alvo), "w", encoding="utf-8") as f:
                    f.write(mutado)
                rc = subprocess.run([comando, tmp], capture_output=True, text=True).returncode
            finally:
                shutil.rmtree(tmp, ignore_errors=True)
            status = {0: "SOBREVIVEU", 1: "MORTO"}.get(rc, "INVALIDO")
            if status == "MORTO":
                mortos += 1
            elif status == "SOBREVIVEU":
                vivos += 1
            else:
                invalidos += 1
            linhas_csv.append([alvo, num, tipo, descricao, status])
            if status == "SOBREVIVEU":
                print(f"SOBREVIVEU {alvo}:{num} [{tipo}] {descricao}")
    validos = mortos + vivos
    print(f"\nmutantes validos={validos} mortos={mortos} sobreviventes={vivos} invalidos={invalidos}")
    print(f"mutation score = {100 * mortos / validos:.1f}%")
    if saida:
        with open(saida, "w", newline="", encoding="utf-8") as f:
            w = csv.writer(f)
            w.writerow(["arquivo", "linha", "operador", "mutacao", "status"])
            w.writerows(linhas_csv)


if __name__ == "__main__":
    main()
