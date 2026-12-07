package com.herramientas.v1.Derivadas.infra.adapter.out.math;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Component;

import com.herramientas.v1.Derivadas.domain.exception.ExpresionMatematicaInvalidaException;
import com.herramientas.v1.Derivadas.domain.model.NumeroComplejo;
import com.herramientas.v1.shared.exception.MathematicalOperationException;

/**
 * Parser de expresiones matematicas f(x) con descenso recursivo.
 * Produce un arbol de expresion evaluable tanto en numeros reales (double)
 * como en numeros complejos ({@link NumeroComplejo}) para soportar
 * derivacion por paso complejo sin dependencias externas.
 *
 * Soporta: +, -, *, /, ^, parentesis, multiplicacion implicita (ej. 2x, 3sin(x)),
 * variable x, constantes pi y e, y funciones:
 * sin, cos, tan, asin, acos, atan, sinh, cosh, tanh, exp, ln, log, log10, sqrt, abs.
 */
@Component
public class ExpresionMatematicaParser {

    public interface NodoExpresion {
        double evaluarReal(double x);

        NumeroComplejo evaluarComplejo(NumeroComplejo z);
    }

    public NodoExpresion parsear(String expresion) {
        if (expresion == null || expresion.isBlank()) {
            throw new ExpresionMatematicaInvalidaException("La expresion matematica no puede estar vacia");
        }
        List<Token> tokens = tokenizar(expresion);
        if (tokens.isEmpty()) {
            throw new ExpresionMatematicaInvalidaException("La expresion matematica no contiene terminos validos");
        }
        Parser parser = new Parser(tokens);
        NodoExpresion nodo = parser.parseExpression();
        if (!parser.isAtEnd()) {
            throw new ExpresionMatematicaInvalidaException(
                    "Token inesperado cerca de '" + parser.peek().texto() + "' en la expresion: " + expresion);
        }
        return nodo;
    }

    // ==================== LEXER ====================

    private enum TipoToken {
        NUMERO, IDENTIFICADOR, MAS, MENOS, POR, DIV, POTENCIA, PAREN_IZQ, PAREN_DER
    }

    private record Token(TipoToken tipo, String texto) {
    }

    private List<Token> tokenizar(String input) {
        List<Token> tokens = new ArrayList<>();
        int n = input.length();
        int i = 0;

        while (i < n) {
            char c = input.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }
            if (Character.isDigit(c) || c == '.') {
                int start = i;
                boolean tienePunto = false;
                while (i < n && (Character.isDigit(input.charAt(i)) || input.charAt(i) == '.')) {
                    if (input.charAt(i) == '.') {
                        if (tienePunto) {
                            throw new ExpresionMatematicaInvalidaException("Numero mal formado cerca de posicion " + i);
                        }
                        tienePunto = true;
                    }
                    i++;
                }
                // Notacion cientifica opcional (ej. 1e-5, 2.5E3)
                if (i < n && (input.charAt(i) == 'e' || input.charAt(i) == 'E')) {
                    int expPos = i + 1;
                    if (expPos < n && (input.charAt(expPos) == '+' || input.charAt(expPos) == '-')) {
                        expPos++;
                    }
                    if (expPos < n && Character.isDigit(input.charAt(expPos))) {
                        i = expPos;
                        while (i < n && Character.isDigit(input.charAt(i))) {
                            i++;
                        }
                    }
                }
                String numStr = input.substring(start, i);
                if (".".equals(numStr)) {
                    throw new ExpresionMatematicaInvalidaException("Punto decimal aislado invalido");
                }
                tokens.add(new Token(TipoToken.NUMERO, numStr));
                continue;
            }
            if (Character.isLetter(c)) {
                int start = i;
                while (i < n && (Character.isLetterOrDigit(input.charAt(i)))) {
                    i++;
                }
                tokens.add(new Token(TipoToken.IDENTIFICADOR, input.substring(start, i).toLowerCase(Locale.ROOT)));
                continue;
            }
            switch (c) {
                case '+' -> tokens.add(new Token(TipoToken.MAS, "+"));
                case '-' -> tokens.add(new Token(TipoToken.MENOS, "-"));
                case '*' -> tokens.add(new Token(TipoToken.POR, "*"));
                case '/' -> tokens.add(new Token(TipoToken.DIV, "/"));
                case '^' -> tokens.add(new Token(TipoToken.POTENCIA, "^"));
                case '(' -> tokens.add(new Token(TipoToken.PAREN_IZQ, "("));
                case ')' -> tokens.add(new Token(TipoToken.PAREN_DER, ")"));
                default -> throw new ExpresionMatematicaInvalidaException(
                        "Caracter no soportado '" + c + "' en la expresion matematica");
            }
            i++;
        }
        return tokens;
    }

    // ==================== PARSER ====================

    private static final class Parser {
        private final List<Token> tokens;
        private int pos = 0;

        Parser(List<Token> tokens) {
            this.tokens = tokens;
        }

        boolean isAtEnd() {
            return pos >= tokens.size();
        }

        Token peek() {
            return tokens.get(pos);
        }

        Token advance() {
            return tokens.get(pos++);
        }

        boolean match(TipoToken tipo) {
            if (!isAtEnd() && peek().tipo() == tipo) {
                pos++;
                return true;
            }
            return false;
        }

        // expression := term ( ('+' | '-') term )*
        NodoExpresion parseExpression() {
            NodoExpresion left = parseTerm();
            while (!isAtEnd()) {
                if (match(TipoToken.MAS)) {
                    NodoExpresion right = parseTerm();
                    NodoExpresion l = left;
                    left = new NodoExpresion() {
                        @Override
                        public double evaluarReal(double x) {
                            return checkFinite(l.evaluarReal(x) + right.evaluarReal(x));
                        }

                        @Override
                        public NumeroComplejo evaluarComplejo(NumeroComplejo z) {
                            return l.evaluarComplejo(z).add(right.evaluarComplejo(z));
                        }
                    };
                } else if (match(TipoToken.MENOS)) {
                    NodoExpresion right = parseTerm();
                    NodoExpresion l = left;
                    left = new NodoExpresion() {
                        @Override
                        public double evaluarReal(double x) {
                            return checkFinite(l.evaluarReal(x) - right.evaluarReal(x));
                        }

                        @Override
                        public NumeroComplejo evaluarComplejo(NumeroComplejo z) {
                            return l.evaluarComplejo(z).subtract(right.evaluarComplejo(z));
                        }
                    };
                } else {
                    break;
                }
            }
            return left;
        }

        // term := factor ( ('*' | '/' | implicit-mul) factor )*
        NodoExpresion parseTerm() {
            NodoExpresion left = parseFactor();
            while (!isAtEnd()) {
                if (match(TipoToken.POR) || isImplicitMultiplicationStart()) {
                    NodoExpresion right = parseFactor();
                    NodoExpresion l = left;
                    left = new NodoExpresion() {
                        @Override
                        public double evaluarReal(double x) {
                            return checkFinite(l.evaluarReal(x) * right.evaluarReal(x));
                        }

                        @Override
                        public NumeroComplejo evaluarComplejo(NumeroComplejo z) {
                            return l.evaluarComplejo(z).multiply(right.evaluarComplejo(z));
                        }
                    };
                } else if (match(TipoToken.DIV)) {
                    NodoExpresion right = parseFactor();
                    NodoExpresion l = left;
                    left = new NodoExpresion() {
                        @Override
                        public double evaluarReal(double x) {
                            double denom = right.evaluarReal(x);
                            if (denom == 0.0) {
                                throw new MathematicalOperationException("Division entre cero al evaluar en x = " + x);
                            }
                            return checkFinite(l.evaluarReal(x) / denom);
                        }

                        @Override
                        public NumeroComplejo evaluarComplejo(NumeroComplejo z) {
                            return l.evaluarComplejo(z).divide(right.evaluarComplejo(z));
                        }
                    };
                } else {
                    break;
                }
            }
            return left;
        }

        private boolean isImplicitMultiplicationStart() {
            if (isAtEnd()) {
                return false;
            }
            TipoToken t = peek().tipo();
            return t == TipoToken.PAREN_IZQ || t == TipoToken.IDENTIFICADOR;
        }

        // factor := ('+' | '-') factor | power
        NodoExpresion parseFactor() {
            if (match(TipoToken.MAS)) {
                return parseFactor();
            }
            if (match(TipoToken.MENOS)) {
                NodoExpresion inner = parseFactor();
                return new NodoExpresion() {
                    @Override
                    public double evaluarReal(double x) {
                        return checkFinite(-inner.evaluarReal(x));
                    }

                    @Override
                    public NumeroComplejo evaluarComplejo(NumeroComplejo z) {
                        return inner.evaluarComplejo(z).negate();
                    }
                };
            }
            return parsePower();
        }

        // power := primary ( '^' factor )?
        NodoExpresion parsePower() {
            NodoExpresion base = parsePrimary();
            if (match(TipoToken.POTENCIA)) {
                NodoExpresion exponent = parseFactor();
                return new NodoExpresion() {
                    @Override
                    public double evaluarReal(double x) {
                        double b = base.evaluarReal(x);
                        double e = exponent.evaluarReal(x);
                        return checkFinite(Math.pow(b, e));
                    }

                    @Override
                    public NumeroComplejo evaluarComplejo(NumeroComplejo z) {
                        return base.evaluarComplejo(z).pow(exponent.evaluarComplejo(z));
                    }
                };
            }
            return base;
        }

        // primary := NUMERO | 'x' | 'pi' | 'e' | FUNC '(' expression ')' | '(' expression ')'
        NodoExpresion parsePrimary() {
            if (isAtEnd()) {
                throw new ExpresionMatematicaInvalidaException("Fin inesperado de la expresion matematica");
            }
            Token token = advance();
            return switch (token.tipo()) {
                case NUMERO -> {
                    double valor;
                    try {
                        valor = Double.parseDouble(token.texto());
                    } catch (NumberFormatException ex) {
                        throw new ExpresionMatematicaInvalidaException("Numero invalido: " + token.texto(), ex);
                    }
                    yield constante(valor);
                }
                case IDENTIFICADOR -> parseIdentificador(token.texto());
                case PAREN_IZQ -> {
                    NodoExpresion expr = parseExpression();
                    if (!match(TipoToken.PAREN_DER)) {
                        throw new ExpresionMatematicaInvalidaException("Falta cerrar parentesis ')'");
                    }
                    yield expr;
                }
                default -> throw new ExpresionMatematicaInvalidaException(
                        "Token inesperado '" + token.texto() + "'");
            };
        }

        private NodoExpresion parseIdentificador(String nombre) {
            return switch (nombre) {
                case "x" -> new NodoExpresion() {
                    @Override
                    public double evaluarReal(double x) {
                        return x;
                    }

                    @Override
                    public NumeroComplejo evaluarComplejo(NumeroComplejo z) {
                        return z;
                    }
                };
                case "pi" -> constante(Math.PI);
                case "e" -> constante(Math.E);
                default -> parseFuncion(nombre);
            };
        }

        private NodoExpresion parseFuncion(String nombre) {
            if (!match(TipoToken.PAREN_IZQ)) {
                throw new ExpresionMatematicaInvalidaException(
                        "Identificador desconocido '" + nombre
                                + "' (usa 'x' como variable o agrega parentesis si es una funcion)");
            }
            NodoExpresion arg = parseExpression();
            if (!match(TipoToken.PAREN_DER)) {
                throw new ExpresionMatematicaInvalidaException(
                        "Falta cerrar parentesis ')' en la funcion " + nombre);
            }
            return switch (nombre) {
                case "sin", "sen" -> unary(arg, Math::sin, NumeroComplejo::sin);
                case "cos" -> unary(arg, Math::cos, NumeroComplejo::cos);
                case "tan" -> unary(arg, Math::tan, NumeroComplejo::tan);
                case "asin", "arcsin" -> unary(arg, Math::asin, NumeroComplejo::asin);
                case "acos", "arccos" -> unary(arg, Math::acos, NumeroComplejo::acos);
                case "atan", "arctan" -> unary(arg, Math::atan, NumeroComplejo::atan);
                case "sinh" -> unary(arg, Math::sinh, NumeroComplejo::sinh);
                case "cosh" -> unary(arg, Math::cosh, NumeroComplejo::cosh);
                case "tanh" -> unary(arg, Math::tanh, NumeroComplejo::tanh);
                case "exp" -> unary(arg, Math::exp, NumeroComplejo::exp);
                case "ln", "log" -> unary(arg, v -> {
                    if (v <= 0.0) {
                        throw new MathematicalOperationException("Logaritmo natural indefinido para valor <= 0");
                    }
                    return Math.log(v);
                }, NumeroComplejo::ln);
                case "log10" -> unary(arg, v -> {
                    if (v <= 0.0) {
                        throw new MathematicalOperationException("Logaritmo base 10 indefinido para valor <= 0");
                    }
                    return Math.log10(v);
                }, NumeroComplejo::log10);
                case "sqrt" -> unary(arg, v -> {
                    if (v < 0.0) {
                        throw new MathematicalOperationException("Raiz cuadrada real indefinida para valor negativo");
                    }
                    return Math.sqrt(v);
                }, NumeroComplejo::sqrt);
                case "abs" -> unary(arg, Math::abs, NumeroComplejo::absAnalytic);
                default -> throw new ExpresionMatematicaInvalidaException("Funcion matematica no soportada: " + nombre);
            };
        }

        private static NodoExpresion constante(double valor) {
            NumeroComplejo complejo = NumeroComplejo.ofReal(valor);
            return new NodoExpresion() {
                @Override
                public double evaluarReal(double x) {
                    return valor;
                }

                @Override
                public NumeroComplejo evaluarComplejo(NumeroComplejo z) {
                    return complejo;
                }
            };
        }

        private static NodoExpresion unary(
                NodoExpresion arg,
                java.util.function.DoubleUnaryOperator realOp,
                java.util.function.UnaryOperator<NumeroComplejo> complexOp) {
            return new NodoExpresion() {
                @Override
                public double evaluarReal(double x) {
                    return checkFinite(realOp.applyAsDouble(arg.evaluarReal(x)));
                }

                @Override
                public NumeroComplejo evaluarComplejo(NumeroComplejo z) {
                    return complexOp.apply(arg.evaluarComplejo(z));
                }
            };
        }

        private static double checkFinite(double value) {
            if (!Double.isFinite(value)) {
                throw new MathematicalOperationException(
                        "La evaluacion produjo un resultado no finito (NaN o Infinito)");
            }
            return value;
        }
    }
}
