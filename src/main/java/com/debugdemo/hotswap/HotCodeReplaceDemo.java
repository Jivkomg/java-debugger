package com.debugdemo.hotswap;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

/**
 * DEMO: Hot Code Replace (HCR)
 *
 * The JVM supports reloading method bodies while debugging. This lets you
 * fix a bug and see the result without restarting the application.
 *
 * Steps:
 * 1. Start this program in debug mode
 * 2. It loops, calling calculateDiscount() each iteration
 * 3. Set a breakpoint inside calculateDiscount()
 * 4. Observe the bug: the discount calculation is wrong (divides by 10 instead of 100)
 * 5. FIX the code in the editor (change 10 to 100)
 * 6. The IDE applies the change via HCR — the next iteration uses the fixed code
 *
 * Limitations (mention in presentation):
 * - Cannot add/remove fields
 * - Cannot change method signatures
 * - Cannot add/remove methods (standard JVM — DCEVM removes this limitation)
 * - Cannot change class hierarchy
 * - Lambda changes often fail
 */
public class HotCodeReplaceDemo {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Hot Code Replace Demo");
        System.out.println("Press Enter to calculate discount (type 'quit' to exit)");
        while (true) {
            String input = scanner.nextLine();
            if ("quit".equalsIgnoreCase(input.trim())) break;

            BigDecimal price = new BigDecimal("199.99");
            int discountPercent = 15;

            BigDecimal discounted = calculateDiscount(price, discountPercent);
            System.out.printf("Original: %s, Discount: %d%%, Final: %s%n",
                    price, discountPercent, discounted);
        }
    }

    /**
     * BUG: divides by 10 instead of 100. During the demo, fix this live
     * using Hot Code Replace and see the corrected output on the next iteration.
     */
    static BigDecimal calculateDiscount(BigDecimal price, int percent) {
        BigDecimal multiplier = BigDecimal.valueOf(100 - percent)
                .divide(BigDecimal.valueOf(10), 4, RoundingMode.HALF_UP);  // BUG: should be 100
        return price.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
    }
}
