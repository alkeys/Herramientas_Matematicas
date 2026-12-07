package com.herramientas.v1.Derivadas.domain.model;

import com.herramientas.v1.shared.exception.MathematicalOperationException;

/**
 * Numero complejo z = real + imaginario * i.
 * Implementa aritmetica y funciones analiticas complejas para la tecnica de
 * derivada por paso complejo: f'(x) ≈ Im(f(x + i*h)) / h.
 */
public record NumeroComplejo(double real, double imaginario) {

    public static final NumeroComplejo ZERO = new NumeroComplejo(0.0, 0.0);
    public static final NumeroComplejo ONE = new NumeroComplejo(1.0, 0.0);
    public static final NumeroComplejo I = new NumeroComplejo(0.0, 1.0);

    public NumeroComplejo {
        if (!Double.isFinite(real) || !Double.isFinite(imaginario)) {
            throw new MathematicalOperationException("El resultado complejo no es finito (NaN o Infinito)");
        }
    }

    public static NumeroComplejo ofReal(double real) {
        return new NumeroComplejo(real, 0.0);
    }

    public NumeroComplejo add(NumeroComplejo other) {
        return new NumeroComplejo(this.real + other.real, this.imaginario + other.imaginario);
    }

    public NumeroComplejo subtract(NumeroComplejo other) {
        return new NumeroComplejo(this.real - other.real, this.imaginario - other.imaginario);
    }

    public NumeroComplejo negate() {
        return new NumeroComplejo(-this.real, -this.imaginario);
    }

    public NumeroComplejo multiply(NumeroComplejo other) {
        double re = this.real * other.real - this.imaginario * other.imaginario;
        double im = this.real * other.imaginario + this.imaginario * other.real;
        return new NumeroComplejo(re, im);
    }

    public NumeroComplejo divide(NumeroComplejo other) {
        if (other.real == 0.0 && other.imaginario == 0.0) {
            throw new MathematicalOperationException("Division entre cero durante la evaluacion de la funcion");
        }
        // Algoritmo de Smith para evitar overflow/underflow con pasos h muy pequenos
        if (Math.abs(other.real) >= Math.abs(other.imaginario)) {
            double r = other.imaginario / other.real;
            double denom = other.real + other.imaginario * r;
            return new NumeroComplejo(
                    (this.real + this.imaginario * r) / denom,
                    (this.imaginario - this.real * r) / denom);
        } else {
            double r = other.real / other.imaginario;
            double denom = other.imaginario + other.real * r;
            return new NumeroComplejo(
                    (this.real * r + this.imaginario) / denom,
                    (this.imaginario * r - this.real) / denom);
        }
    }

    public NumeroComplejo exp() {
        double expReal = Math.exp(this.real);
        return new NumeroComplejo(expReal * Math.cos(this.imaginario), expReal * Math.sin(this.imaginario));
    }

    public NumeroComplejo ln() {
        double modulus = Math.hypot(this.real, this.imaginario);
        if (modulus == 0.0) {
            throw new MathematicalOperationException("Logaritmo indefinido en 0");
        }
        return new NumeroComplejo(Math.log(modulus), Math.atan2(this.imaginario, this.real));
    }

    public NumeroComplejo log10() {
        return this.ln().divide(ofReal(Math.log(10.0)));
    }

    public NumeroComplejo sqrt() {
        double r = Math.hypot(this.real, this.imaginario);
        if (r == 0.0) {
            return ZERO;
        }
        if (this.real >= 0.0) {
            double u = Math.sqrt((r + this.real) / 2.0);
            double v = this.imaginario / (2.0 * u);
            return new NumeroComplejo(u, v);
        } else {
            double v = Math.copySign(Math.sqrt((r - this.real) / 2.0), this.imaginario);
            double u = v == 0.0 ? 0.0 : this.imaginario / (2.0 * v);
            return new NumeroComplejo(u, v);
        }
    }

    public NumeroComplejo pow(NumeroComplejo exponent) {
        if (exponent.real == 0.0 && exponent.imaginario == 0.0) {
            return ONE;
        }
        // Potencia entera exacta por exponenciacion binaria (soporta bases negativas sin perdida de precision)
        if (exponent.imaginario == 0.0 && exponent.real == Math.rint(exponent.real) && Math.abs(exponent.real) <= 100) {
            int n = (int) exponent.real;
            return powInt(n);
        }
        if (this.real == 0.0 && this.imaginario == 0.0) {
            if (exponent.imaginario == 0.0 && exponent.real > 0.0) {
                return ZERO;
            }
            throw new MathematicalOperationException("Potencia indefinida para base 0 con exponente <= 0");
        }
        return this.ln().multiply(exponent).exp();
    }

    private NumeroComplejo powInt(int n) {
        if (n < 0) {
            return ONE.divide(powInt(-n));
        }
        NumeroComplejo result = ONE;
        NumeroComplejo base = this;
        int exp = n;
        while (exp > 0) {
            if ((exp & 1) == 1) {
                result = result.multiply(base);
            }
            exp >>= 1;
            if (exp > 0) {
                base = base.multiply(base);
            }
        }
        return result;
    }

    public NumeroComplejo sin() {
        return new NumeroComplejo(
                Math.sin(this.real) * Math.cosh(this.imaginario),
                Math.cos(this.real) * Math.sinh(this.imaginario));
    }

    public NumeroComplejo cos() {
        return new NumeroComplejo(
                Math.cos(this.real) * Math.cosh(this.imaginario),
                -Math.sin(this.real) * Math.sinh(this.imaginario));
    }

    public NumeroComplejo tan() {
        return this.sin().divide(this.cos());
    }

    public NumeroComplejo sinh() {
        return new NumeroComplejo(
                Math.sinh(this.real) * Math.cos(this.imaginario),
                Math.cosh(this.real) * Math.sin(this.imaginario));
    }

    public NumeroComplejo cosh() {
        return new NumeroComplejo(
                Math.cosh(this.real) * Math.cos(this.imaginario),
                Math.sinh(this.real) * Math.sin(this.imaginario));
    }

    public NumeroComplejo tanh() {
        return this.sinh().divide(this.cosh());
    }

    public NumeroComplejo asin() {
        // asin(z) = -i * ln(i*z + sqrt(1 - z^2))
        NumeroComplejo inner = I.multiply(this).add(ONE.subtract(this.multiply(this)).sqrt());
        return I.negate().multiply(inner.ln());
    }

    public NumeroComplejo acos() {
        return ofReal(Math.PI / 2.0).subtract(this.asin());
    }

    public NumeroComplejo atan() {
        // atan(z) = (i / 2) * ln((i + z) / (i - z))
        NumeroComplejo ratio = I.add(this).divide(I.subtract(this));
        return new NumeroComplejo(0.0, 0.5).multiply(ratio.ln());
    }

    /**
     * Continuacion analitica de |x| para paso complejo (x != 0).
     */
    public NumeroComplejo absAnalytic() {
        if (this.real == 0.0) {
            throw new MathematicalOperationException("La funcion abs(x) no es derivable en x = 0");
        }
        return this.real > 0.0 ? this : this.negate();
    }
}
