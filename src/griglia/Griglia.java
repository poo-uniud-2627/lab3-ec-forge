// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
// Consegna 6: la Griglia<T>. Scadenza: domenica 29 novembre 2026. Il pezzo mancante: i campi e i corpi dei metodi.
package griglia;

import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;


/**
 * Una griglia di righe × colonne caselle, per qualunque tipo di valore T. Ogni casella è vuota o
 * contiene un valore (mai null). Le righe e le colonne si contano da 0, dall'alto e da sinistra.
 *
 * IL PEZZO MANCANTE: i campi e i corpi dei metodi segnati «scrivete qui». I contratti sono nei commenti.
 * Non cambiate le intestazioni dei metodi (nome, parametri, tipo restituito) né quella della classe.
 */
public class Griglia<T> implements Iterable<T> {
    private int numeroRighe;
    private int numeroColonne;
    private int numeroCaselle;
    private List<T> caselle;
    /**
     * Una griglia con tutte le caselle vuote. Se righe < 1 o colonne < 1 lancia IllegalArgumentException.
     */
    public Griglia(int righe, int colonne) {
        if (righe < 1 || colonne < 1) {
            throw new IllegalArgumentException("Righe e colonne devono essere almeno una");
        }
        this.numeroRighe = righe;
        this.numeroColonne = colonne;
        this.numeroCaselle = righe * colonne;
        this.caselle = new ArrayList<>();
        for (int i = 0; i < this.numeroCaselle; i++) {
            this.caselle.add(null);
        }
    }

    /** Quante righe ha la griglia. */
    public int getRighe() {
        return numeroRighe;
    }

    /** Quante colonne ha la griglia. */
    public int getColonne() {
        return numeroColonne;
    }

    /** Vero se la casella (riga, colonna) è dentro la griglia. */
    public boolean isDentro(int riga, int colonna) {
        return riga >= 0 && riga < numeroRighe
            && colonna >= 0 && colonna < numeroColonne;
    }

    /** Il valore nella casella, null se è vuota. Se la casella è fuori lancia IllegalArgumentException. */
    public T get(int riga, int colonna) {
        if (isDentro(riga, colonna) == false) {
            throw new IllegalArgumentException("La casella cercata non esiste.");
        } 
        return caselle.get(getIndex(riga, colonna));
    }

    /**
     * Mette valore nella casella, al posto di quello che c'era. Se la casella è fuori, o valore è null,
     * lancia IllegalArgumentException e non cambia niente.
     */
    public void metti(int riga, int colonna, T valore) {
        if (isDentro(riga, colonna) == false || valore == null) {
            throw new IllegalArgumentException("casella o valore non validi.");
        }
        caselle.set(getIndex(riga, colonna), valore);
    }

    /** Svuota la casella (se era già vuota non cambia niente). Se è fuori lancia IllegalArgumentException. */
    public void svuota(int riga, int colonna) {
        if (isDentro(riga, colonna) == false) {
            throw new IllegalArgumentException("casella non valida");
        }
        caselle.set(getIndex(riga, colonna), null);
    }

    /** Vero se la casella è vuota. Se è fuori lancia IllegalArgumentException. */
    public boolean isVuota(int riga, int colonna) {
        if (isDentro(riga, colonna) == false) {
            throw new IllegalArgumentException("casella non valida");
        }
        return caselle.get(getIndex(riga, colonna)) == null;
    }

    /** Vero se nessuna casella è vuota. */
    public boolean isPiena() {
        for (int i = 0; i < numeroCaselle; i++) {
            if (caselle.get(i) == null) {
                return false;
            }
        }
        return true;
    }

    /**
     * I valori della riga, da sinistra a destra, con null per le caselle vuote. È una lista nuova: se poi
     * cambia la griglia, la lista non cambia; e se la lista si lascia cambiare, cambiarla non cambia la
     * griglia. Se la riga è fuori lancia IllegalArgumentException.
     */
    public List<T> riga(int riga) {
        List<T> row = new ArrayList<>();
        if (isDentro(riga, 0) == false) {
            throw new IllegalArgumentException("La riga cercata non esiste.");
        } 
        for (int i = 0; i < numeroColonne; i++) {
            row.add(get(riga, i));
        }
        return row;
    }

    /**
     * I valori della colonna, dall'alto in basso, con null per le caselle vuote. È una lista nuova, come
     * per riga. Se la colonna è fuori lancia IllegalArgumentException.
     */
    public List<T> colonna(int colonna) {
        List<T> col = new ArrayList<>();
        if (isDentro(0, colonna) == false) {
            throw new IllegalArgumentException("La colonna cercata non esiste.");
        } 
        for (int i = 0; i < numeroRighe; i++) {
            col.add(get(i, colonna));
        }
        return col;
    }

    private List<T> diagonaleUno(int n) {
        List<T> diag1 = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            diag1.add(get(i, i));
        }
        return diag1;
    }

    private List<T> diagonaleDue(int n) {
        List<T> diag2 = new ArrayList<>();
        for (int i = n-1; i >= 0; i--) {
            diag2.add(get(n-i-1, i));
        }
        return diag2;
    }

    /**
     * Tutte le linee della griglia, ognuna una lista nuova come per riga (con null per le caselle vuote):
     * prima le righe (dalla 0), poi le colonne (dalla 0); se la griglia è quadrata, poi la diagonale da (0, 0) a
     * (righe - 1, colonne - 1) e quella da (0, colonne - 1) a (righe - 1, 0).
     */
    public List<List<T>> linee() {
        List<List<T>> lines = new ArrayList<>();
        for (int i = 0; i < numeroRighe; i++) {
            lines.add(riga(i));
        }
        for (int i = 0; i < numeroColonne; i++) {
            lines.add(colonna(i));
        }
        if (numeroRighe == numeroColonne) {
            lines.add(diagonaleUno(numeroRighe));
            lines.add(diagonaleDue(numeroRighe));
        }
        return lines;
    }

    /**
     * Il tris: guarda le linee nell'ordine di linee() e restituisce il valore della prima linea piena di valori
     * uguali (equals): ogni casella della linea è piena, e il suo valore è uguale a quello della prima casella.
     * Se nessuna linea è così, restituisce null.
     * Promette: non cambia la griglia.
     * Esempio: in una Griglia<Segno>, tris() è il segno che ha fatto tris, o null se nessuno l'ha fatto.
     */
    // public T tris() {
    //     for (int i = 0; i < linee().size(); i ++) {
    //         T segno = linee().get(i).get(0);
    //         for (T casella : linee().get(i)) {
    //             if (casella == null || !casella.equals(segno)) {
    //                 break;
    //             }
    //         }
    //         return segno;
    //     }
    //     return null; 
    // }
    public T tris() {
        List<List<T>> linee = linee();

        for (List<T> linea : linee) {
            T segno = linea.get(0);

            if (segno == null) {
                continue;
            }

            boolean tris = true;

            for (T casella : linea) {
                if (casella == null || !casella.equals(segno)) {
                    tris = false;
                    break;
                }
            }

            if (tris) {
                return segno;
            }
        }

        return null;
    }


    /** La griglia riga per riga, con un punto per le caselle vuote e i valori scritti con il loro toString. */
    @Override
    public String toString() {
        StringBuilder s = new StringBuilder();
        for (int r = 0; r < getRighe(); r++) {
            for (int c = 0; c < getColonne(); c++) {
                T x = get(r, c);
                s.append(c == 0 ? "" : " ").append(x == null ? "." : x.toString());
            }
            s.append("\n");
        }
        return s.toString();
    }

    
    
    
    @Override
    public Iterator<T> iterator() {
        List<T> pieni = new ArrayList<>();
        for (T x : caselle) {
            if (x != null) {
                pieni.add(x);
            }
        }
        return pieni.iterator();
    }

    private int getIndex(int riga, int colonna) {
        return riga * numeroColonne + colonna;
    }
}
