package lab01_randomness;

import java.util.function.IntSupplier;
import java.util.random.RandomGenerator;

/** The only place that knows about randomness. Production: new SixSidedDie(new Random()). */
public class SixSidedDie implements IntSupplier {
    private final RandomGenerator rng;

    public SixSidedDie(RandomGenerator rng) {
        this.rng = rng;
    }

    @Override
    public int getAsInt() {
        return rng.nextInt(1, 7);
    }
}
