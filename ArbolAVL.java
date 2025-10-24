import java.util.LinkedList;
import java.util.Queue;

public class ArbolAVL {

    /**
     * ===================================================================
     * CLASE NODOAVL
     * ===================================================================
     * Representa cada nodo del árbol. Almacena el valor,
     * la altura del subárbol que nace de él, y sus hijos.
     */
    class NodoAVL {
        int valor;
        int altura;
        NodoAVL izquierdo;
        NodoAVL derecho;

        NodoAVL(int valor) {
            this.valor = valor;
            this.altura = 1; // Un nodo hoja siempre tiene altura 1
        }
    }

    NodoAVL raiz;
    private int rotaciones = 0;

    /**
     * Inserta un nuevo valor en el árbol.
     */
    public void insertar(int valor) {
        System.out.println("\nInsertando: " + valor);
        raiz = insertarNodo(raiz, valor);
    }

    /**
     * Imprime el árbol en orden (Izquierdo, Raíz, Derecho)
     */
    public void imprimirEnOrden() {
        System.out.print("Árbol (en orden): ");
        imprimirEnOrdenRec(raiz);
        System.out.println();
    }

    /**
     * Imprime el árbol por niveles
     * (nivel 0 = raíz, nivel 1 = hijos, nivel 2 = nietos, etc.)
     */
    public void imprimirPorNiveles() {
        if (raiz == null) {
            System.out.println("(Árbol vacío)");
            return;
        }

        System.out.println("Árbol por niveles:");
        Queue<NodoAVL> cola = new LinkedList<>();
        cola.add(raiz);
        int nivel = 0;

        while (!cola.isEmpty()) {
            int size = cola.size();
            System.out.print("Nivel " + nivel + ": ");

            for (int i = 0; i < size; i++) {
                NodoAVL actual = cola.poll();
                System.out.print(actual.valor + "(FB=" + getBalance(actual) + ") ");

                if (actual.izquierdo != null) cola.add(actual.izquierdo);
                if (actual.derecho != null) cola.add(actual.derecho);
            }
            System.out.println();
            nivel++;
        }
    }

    // =================== AUXILIARES AVL ======================

    private int getAltura(NodoAVL nodo) {
        return (nodo == null) ? 0 : nodo.altura;
    }

    private int getBalance(NodoAVL nodo) {
        if (nodo == null) return 0;
        return getAltura(nodo.izquierdo) - getAltura(nodo.derecho);
    }

    private void actualizarAltura(NodoAVL nodo) {
        nodo.altura = 1 + Math.max(getAltura(nodo.izquierdo), getAltura(nodo.derecho));
    }

    // =================== ROTACIONES ======================

    private NodoAVL rotacionDerecha(NodoAVL y) {
        System.out.println("  -> Rotación Simple Derecha en: " + y.valor);
        rotaciones++;

        NodoAVL x = y.izquierdo;
        NodoAVL T2 = x.derecho;

        x.derecho = y;
        y.izquierdo = T2;

        actualizarAltura(y);
        actualizarAltura(x);

        return x;
    }

    private NodoAVL rotacionIzquierda(NodoAVL x) {
        System.out.println("  -> Rotación Simple Izquierda en: " + x.valor);
        rotaciones++;

        NodoAVL y = x.derecho;
        NodoAVL T2 = y.izquierdo;

        y.izquierdo = x;
        x.derecho = T2;

        actualizarAltura(x);
        actualizarAltura(y);

        return y;
    }

    // =================== INSERCIÓN ======================

    private NodoAVL insertarNodo(NodoAVL nodo, int valor) {
        if (nodo == null) return new NodoAVL(valor);

        if (valor < nodo.valor) {
            nodo.izquierdo = insertarNodo(nodo.izquierdo, valor);
        } else if (valor > nodo.valor) {
            nodo.derecho = insertarNodo(nodo.derecho, valor);
        } else {
            return nodo; // No se permiten duplicados
        }

        actualizarAltura(nodo);
        int balance = getBalance(nodo);

        // Casos de desbalance
        if (balance > 1 && valor < nodo.izquierdo.valor) return rotacionDerecha(nodo);
        if (balance < -1 && valor > nodo.derecho.valor) return rotacionIzquierda(nodo);
        if (balance > 1 && valor > nodo.izquierdo.valor) {
            System.out.println("  -> Desbalance Izquierda-Derecha en: " + nodo.valor);
            nodo.izquierdo = rotacionIzquierda(nodo.izquierdo);
            return rotacionDerecha(nodo);
        }
        if (balance < -1 && valor < nodo.derecho.valor) {
            System.out.println("  -> Desbalance Derecha-Izquierda en: " + nodo.valor);
            nodo.derecho = rotacionDerecha(nodo.derecho);
            return rotacionIzquierda(nodo);
        }

        return nodo;
    }

    private void imprimirEnOrdenRec(NodoAVL nodo) {
        if (nodo != null) {
            imprimirEnOrdenRec(nodo.izquierdo);
            System.out.print(nodo.valor + "(FB=" + getBalance(nodo) + ") ");
            imprimirEnOrdenRec(nodo.derecho);
        }
    }

    // =================== MAIN ======================

    public static void main(String[] args) {
        ArbolAVL arbol = new ArbolAVL();

        int[] valores = {30, 20, 40, 10, 25, 5, 35};

        long inicio = System.nanoTime();
        for (int valor : valores) {
            arbol.insertar(valor);
            arbol.imprimirEnOrden();
            arbol.imprimirPorNiveles(); // <-- Nueva forma de impresión
        }
        long fin = System.nanoTime();

        double tiempoMs = (fin - inicio) / 1_000_000.0;

        System.out.println("\n--- Resultado Final ---");
        arbol.imprimirPorNiveles();
        System.out.println("\nRotaciones totales: " + arbol.rotaciones);
        System.out.printf("Tiempo total: %.3f ms%n", tiempoMs);
    }
}
