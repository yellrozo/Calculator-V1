package com.example.calculator;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {
    private Button buttonAdd, buttonSubtract, buttonDivide, buttonMultiply, buttonClean, buttonPower;
    private TextView operation, result;
    private EditText number1, number2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Инициализация элементов
        buttonAdd = findViewById(R.id.buttonAdd);
        buttonSubtract = findViewById(R.id.buttonSubtract);
        buttonClean = findViewById(R.id.buttonClean);
        buttonDivide = findViewById(R.id.buttonDivide);
        buttonMultiply = findViewById(R.id.buttonMultiply);
        buttonPower = findViewById(R.id.buttonPower);
        operation = findViewById(R.id.operation);
        result = findViewById(R.id.result);
        number1 = findViewById(R.id.number1);
        number2 = findViewById(R.id.number2);

        // Установка слушателей нажатия для кнопок
        buttonAdd.setOnClickListener(this);
        buttonSubtract.setOnClickListener(this);
        buttonDivide.setOnClickListener(this);
        buttonMultiply.setOnClickListener(this);
        buttonClean.setOnClickListener(this);
        buttonPower.setOnClickListener(this);

        // Автоматически показываем клавиатуру при запуске приложения
        showKeyboard();

        // Устанавливаем фокус на первое поле ввода
        number1.requestFocus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Показываем клавиатуру каждый раз, когда активность становится видимой
        showKeyboard();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            // Показываем клавиатуру, когда окно получает фокус
            showKeyboard();
        }
    }

    private void showKeyboard() {
        // Используем postDelayed чтобы дать время для отрисовки UI
        number1.postDelayed(new Runnable() {
            @Override
            public void run() {
                InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                if (imm != null) {
                    // Показываем клавиатуру принудительно
                    imm.showSoftInput(number1, InputMethodManager.SHOW_IMPLICIT);
                    // Также пробуем альтернативный метод
                    imm.toggleSoftInput(InputMethodManager.SHOW_FORCED, 0);
                }
            }
        }, 100);
    }

    // Метод для принудительного показа клавиатуры при касании любого поля
    private void setupEditTextListeners() {
        View.OnClickListener fieldClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showKeyboard();
            }
        };

        number1.setOnClickListener(fieldClickListener);
        number2.setOnClickListener(fieldClickListener);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void onClick(View v) {
        float num1 = 0;
        float num2 = 0;
        float res = 0;

        // НЕ скрываем клавиатуру при нажатии на кнопки операций
        // Клавиатура остается видимой постоянно

        // Проверка на пустые поля перед парсингом
        if (number1.getText().toString().isEmpty() || number2.getText().toString().isEmpty()) {
            result.setText("Введите числа");
            // Перефокусируемся на первое поле, если оно пустое
            if (number1.getText().toString().isEmpty()) {
                number1.requestFocus();
            } else {
                number2.requestFocus();
            }
            return;
        }

        try {
            num1 = Float.parseFloat(number1.getText().toString());
            num2 = Float.parseFloat(number2.getText().toString());
        } catch (NumberFormatException e) {
            result.setText("Ошибка ввода");
            number1.requestFocus();
            return;
        }

        int viewId = v.getId();

        if (viewId == R.id.buttonDivide) {
            operation.setText("/");
            if (num2 != 0) {
                res = num1 / num2;
            } else {
                result.setText("Деление на 0!");
                return;
            }
        } else if (viewId == R.id.buttonMultiply) {
            operation.setText("*");
            res = num1 * num2;
        } else if (viewId == R.id.buttonSubtract) {
            operation.setText("-");
            res = num1 - num2;
        } else if (viewId == R.id.buttonAdd) {
            operation.setText("+");
            res = num1 + num2;
        } else if (viewId == R.id.buttonPower) {
            operation.setText("^");
            // Возведение в степень с использованием Math.pow
            res = (float) Math.pow(num1, num2);
        } else if (viewId == R.id.buttonClean) {
            number1.setText("");
            number2.setText("");
            operation.setText("+");
            result.setText("");
            number1.requestFocus(); // Возвращаем фокус на первое поле после очистки
            return;
        }

        // Форматируем результат для красивого отображения
        if (res == (long) res) {
            // Если число целое, убираем десятичную часть
            result.setText(String.valueOf((long) res));
        } else {
            // Если дробное, оставляем до 6 знаков после запятой
            String formattedResult = String.format("%.6f", res);
            // Убираем лишние нули в конце
            formattedResult = formattedResult.replaceAll("0*$", "");
            formattedResult = formattedResult.replaceAll("\\.$", "");
            result.setText(formattedResult);
        }

        // После вычисления возвращаем фокус на первое поле для продолжения ввода
        number1.requestFocus();
    }
}