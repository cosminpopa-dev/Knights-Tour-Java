# Calul pe tabla de sah (Knight's Tour)

## Introducere
Proiectul implementeaza o aplicatie Java care rezolva problema clasica a calului pe tabla de sah. Problema consta in gasirea unui drum prin care un cal de sah parcurge toate patratele unei table NxN exact o singura data.

## Descrierea problemei
Pe o tabla de sah de dimensiune NxN (unde N poate fi intre 4 si 20), un cal porneste dintr-un patrat ales de utilizator. Calul se deplaseaza conform regulilor sahului (in forma de L). Scopul este ca acesta sa viziteze fiecare patrat al tablei exact o singura data.

## Algoritmul folosit — Warnsdorff
Am ales algoritmul Warnsdorff deoarece backtracking-ul clasic devine foarte lent pe table mari (de exemplu pe 8x8 poate dura minute, iar pe 20x20 ar fi impracticabil).

Principiul algoritmului: la fiecare pas, calul se muta pe patratul vecin care are cele mai putine mutari viitoare disponibile (gradul minim). Astfel se evita fundaturile si se gaseste o solutie rapid.

Pentru a genera mai multe solutii diferite, atunci cand exista mai multe patrate cu acelasi grad minim, alegerea se face aleator. Aplicatia gaseste pana la 3 solutii distincte.

## Structura proiectului
```
KnightsTour/
├── src/
│   ├── Main.java    - Porneste aplicatia
│   ├── Board.java   - Tabla de sah (matrice NxN)
│   ├── Solver.java  - Algoritmul Warnsdorff
│   └── GUI.java     - Interfata grafica
└── README.md
```

## Structuri de date
- **int[][]** — matricea tablei, retine ordinea in care au fost vizitate patratele (0 = nevizitat)
- **List<int[]>** — drumul parcurs de cal (lista de perechi [linie, coloana])
- **List<List<int[]>>** — lista celor 3 solutii gasite
- **int[]** — vectorii de deplasare ai calului (cele 8 mutari posibile in forma de L)

## Managementul datelor
Mutarile si solutiile pot fi salvate intr-un fisier text (.txt) prin intermediul butonului "Salveaza". Fisierul contine dimensiunea tablei, pozitia de start si lista completa a mutarilor.

## Mod de utilizare
1. Se selecteaza dimensiunea tablei (4-20) si se apasa "Tabla noua"
2. Se da click pe un patrat pentru a plasa calul
3. Se apasa "Gaseste solutii"
4. Se poate regla viteza animatiei cu slider-ul (stanga = lent, dreapta = rapid)
5. Se poate naviga intre solutii cu "Solutia urmatoare"
6. Se pot salva mutarile cu "Salveaza"

## Compilare si rulare
```
cd src
javac *.java
java Main
```
Necesita Java 8 sau mai nou.

## Concluzii
Algoritmul Warnsdorff s-a dovedit eficient pentru rezolvarea problemei calului, gasind solutii aproape instantaneu chiar si pe table de 20x20 (400 de patrate). Comparativ, backtracking-ul clasic devine impracticabil incepand cu dimensiuni de 8x8.

## Bibliografie
- Warnsdorff's rule — https://en.wikipedia.org/wiki/Knight%27s_tour#Warnsdorff's_rule
- Oracle Java Documentation — https://docs.oracle.com/javase/8/docs/api/
