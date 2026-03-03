package AdivinaNumero.app;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Random;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

// UI Elements (Vistas)
private TextView tvMessage, tvAttempts, tvTitle;
private EditText etGuess;
private Button btnSubmit, btnEasy, btnMedium, btnHard, btnReset;

// Game Logic Variables
private int secretNumber;      // El número a adivinar
private int attemptsLeft;      // Intentos restantes
private int maxRange;          // El límite superior (ej. 10, 50, 100)
private int maxAttempts;       // Intentos máximos permitidos
private String currentDifficulty = "Fácil"; // Dificultad actual
private Random random;          // Generador de números aleatorios

@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_main); // Enlaza el XML

    // 1. Inicializar el generador aleatorio
    random = new Random();

    // 2. Conectar las variables Java con los IDs del XML
    tvTitle = findViewById(R.id.tvTitle);
    tvMessage = findViewById(R.id.tvMessage);
    tvAttempts = findViewById(R.id.tvAttempts);
    etGuess = findViewById(R.id.etGuess);
    btnSubmit = findViewById(R.id.btnSubmit);
    btnEasy = findViewById(R.id.btnEasy);
    btnMedium = findViewById(R.id.btnMedium);
    btnHard = findViewById(R.id.btnHard);
    btnReset = findViewById(R.id.btnReset);

    // 3. Asignar el listener de clicks (this = esta clase)
    btnSubmit.setOnClickListener(this);
    btnEasy.setOnClickListener(this);
    btnMedium.setOnClickListener(this);
    btnHard.setOnClickListener(this);
    btnReset.setOnClickListener(this);

    // 4. Iniciar el juego con la dificultad por defecto (Fácil)
    startGame(10, 5); // Rango 10, 5 intentos
    tvTitle.setText("Adivina el Número (Fácil)");
}

/**
 * Inicia una nueva partida con un rango y número de intentos específicos.
 * @param range El número máximo a adivinar (ej. 10, 50, 100)
 * @param attempts Intentos máximos permitidos
 */
private void startGame(int range, int attempts) {
    // Algoritmo simple: generar un número entre 1 y range
    this.maxRange = range;
    this.maxAttempts = attempts;
    this.attemptsLeft = attempts;
    // nextInt(range) da 0 a range-1. Sumamos 1 para que sea de 1 a range.
    this.secretNumber = random.nextInt(range) + 1;

    // Actualizar la UI para reflejar el nuevo estado
    tvMessage.setText("Adivina un número entre 1 y " + range);
    tvAttempts.setText("Intentos restantes: " + attemptsLeft);
    etGuess.setText(""); // Limpiar el campo de texto
    etGuess.setEnabled(true); // Habilitar el campo por si estaba deshabilitado
    btnSubmit.setEnabled(true); // Habilitar el botón de enviar
}

@Override
public void onClick(View v) {
    // ¿Qué botón fue presionado? (Algoritmo de decisión múltiple)
    if (v.getId() == R.id.btnEasy) {
        currentDifficulty = "Fácil";
        tvTitle.setText("Adivina el Número (Fácil)");
        startGame(10, 5); // Nuevo juego: 1-10, 5 intentos

    } else if (v.getId() == R.id.btnMedium) {
        currentDifficulty = "Medio";
        tvTitle.setText("Adivina el Número (Medio)");
        startGame(50, 7); // Nuevo juego: 1-50, 7 intentos

    } else if (v.getId() == R.id.btnHard) {
        currentDifficulty = "Difícil";
        tvTitle.setText("Adivina el Número (Difícil)");
        startGame(100, 8); // Nuevo juego: 1-100, 8 intentos

    } else if (v.getId() == R.id.btnReset) {
        // Reinicia el juego con la misma dificultad actual
        Toast.makeText(this, "Reiniciando juego...", Toast.LENGTH_SHORT).show();
        if ("Fácil".equals(currentDifficulty)) {
            startGame(10, 5);
        } else if ("Medio".equals(currentDifficulty)) {
            startGame(50, 7);
        } else {
            startGame(100, 8);
        }

    } else if (v.getId() == R.id.btnSubmit) {
        // ¡El jugador está intentando adivinar!
        processGuess();
    }
}

/**
 * Procesa el número ingresado por el usuario y lo compara con el secreto.
 */
private void processGuess() {
    String guessText = etGuess.getText().toString();

    // Validación de entrada (Algoritmo de validación)
    if (guessText.isEmpty()) {
        Toast.makeText(this, "Ingresa un número", Toast.LENGTH_SHORT).show();
        return; // Salir del método
    }

    try {
        int guess = Integer.parseInt(guessText);

        // Validación de rango
        if (guess < 1 || guess > maxRange) {
            tvMessage.setText("¡Fuera de rango! Debe ser entre 1 y " + maxRange);
            return;
        }

        // Restar un intento
        attemptsLeft--;
        tvAttempts.setText("Intentos restantes: " + attemptsLeft);

        // Algoritmo de comparación (Lógica principal del juego)
        if (guess == secretNumber) {
            // GANASTE
            tvMessage.setText("¡FELICIDADES! Adivinaste el " + secretNumber);
            tvAttempts.setText("¡Ganaste con " + (maxAttempts - attemptsLeft) + " intentos!");
            disableGameControls(); // No permitir más intentos
            Toast.makeText(this, "¡Eres un ganador!", Toast.LENGTH_LONG).show();

        } else if (attemptsLeft == 0) {
            // PERDISTE (Sin intentos)
            tvMessage.setText("¡PERDISTE! El número era: " + secretNumber);
            disableGameControls();
            Toast.makeText(this, "Mejor suerte la próxima vez", Toast.LENGTH_LONG).show();

        } else {
            // SIGUE JUGANDO (Pista)
            if (guess < secretNumber) {
                tvMessage.setText("El número es MAYOR. Sigue intentando.");
            } else {
                tvMessage.setText("El número es MENOR. Sigue intentando.");
            }
        }

        // Limpiar el campo de texto para el siguiente intento
        etGuess.setText("");

    } catch (NumberFormatException e) {
        // Si el usuario escribe letras en lugar de números
        Toast.makeText(this, "Error: Debes ingresar un número válido", Toast.LENGTH_SHORT).show();
    }
}

    /**
     * Deshabilita los controles de juego cuando la partida termina.
     */
    private void disableGameControls() {
        etGuess.setEnabled(false); // No se puede escribir
        btnSubmit.setEnabled(false); // No se puede enviar
        // Nota: Los botones de dificultad y reset siguen activos para reiniciar.
    }
}
// FIN DE LA CLASE