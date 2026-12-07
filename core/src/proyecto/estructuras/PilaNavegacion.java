package proyecto.estructuras;

import com.badlogic.gdx.Screen;

import java.util.Stack;

public class PilaNavegacion {
    private final Stack<Screen> pila = new Stack<>();

    public void apilar(Screen p) {
        pila.push(p);
    }

    public Screen desapilar() {
        return pila.pop();
    }

    public Screen actual() {
        return pila.peek();
    }

    public boolean vacia() {
        return pila.empty();
    }

    public int cantidad() {
        return pila.size();
    }
}
