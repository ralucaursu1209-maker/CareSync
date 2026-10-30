package ro.caresync.domain;

public record RaportProgramari(
        long total,
        long active,
        long anulate,
        long finalizate
) {

    public RaportProgramari {
        if (total < 0 || active < 0 || anulate < 0 || finalizate < 0) {
            throw new IllegalArgumentException(
                    "Numărul programărilor nu poate fi negativ."
            );
        }

        long suma;

        try {
            suma = Math.addExact(
                    Math.addExact(active, anulate),
                    finalizate
            );
        } catch (ArithmeticException exceptie) {
            throw new IllegalArgumentException(
                    "Numărul programărilor este prea mare.",
                    exceptie
            );
        }

        if (total != suma) {
            throw new IllegalArgumentException(
                    "Totalul trebuie să fie egal cu suma "
                            + "programărilor active, anulate și finalizate."
            );
        }
    }
}