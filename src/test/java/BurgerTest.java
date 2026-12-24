import jdk.jfr.Description;
import org.junit.Before;
import org.junit.Test;
import io.qameta.allure.junit4.DisplayName;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import praktikum.Bun;
import praktikum.Burger;
import praktikum.Ingredient;
import praktikum.IngredientType;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)

public class BurgerTest {

    @Mock
    Bun bun;

    @Mock
    Ingredient ingredient;

    Burger burger;

    @Before
    public void setUp() {
        burger = new Burger();
        burger.setBuns(bun);
        burger.addIngredient(ingredient);
    }

    @Test
    @DisplayName("setBuns сохраняет переданную булочку по ссылке в burger.bun")
    @Description("Проверяет, что setBuns присваивает переданный объект bun полю burger.bun без создания копии")
    public void setBunsSavesBun() {
        assertSame("setBuns должен сохранять переданную булочку в поле bun",
                bun, burger.bun);
    }

    @Test
    @DisplayName("Добавление ингредиентов в список")
    @Description("Проверяет,что добавленный ингредиент попал в список")
    public void addIngredientAddsToList() {
        assertTrue("добавленный ингредиент должен попасть в список",
                burger.ingredients.contains(ingredient));
    }

    @Test
    @DisplayName("Удаление ингридиента")
    @Description("Проверяет, что removeIngredient удаляет элемент строго по переданному индексу (в данном случае 0) и что этот элемент более не содержится в списке")
    public void removeIngredientRemovesOnlyByIndex() {
        burger.removeIngredient(0);
        assertFalse("после удаления список не должен содержать ингредиент",
                burger.ingredients.contains(ingredient));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    @DisplayName("Удаление ингридиента с некорректным индексом")
    @Description("Проверка, удаления ингридиента с некорректным индексом")
    public void removeIngredientWithWrongIndexThrows() {
        burger.removeIngredient(5);
    }


    @Test
    @DisplayName("Расчет стоимости")
    @Description("Проверка расчета стоимости 2 булочек + 1 ингредиент")
    public void getPriceReturnsBunPriceTimesTwoPlusIngredients() {
        when(bun.getPrice()).thenReturn(100F);
        when(ingredient.getPrice()).thenReturn(50F);

        // булочка сверху и снизу (100 * 2) + один ингредиент (50)
        assertEquals("цена считается неверно", 250F, burger.getPrice(), 0.001F);

        verify(bun, times(1)).getPrice();
        verify(ingredient, times(1)).getPrice();
    }



    @RunWith(Parameterized.class)
    public static class MoveIngredientTest {

        private final int from;
        private final int to;

        public MoveIngredientTest(int from, int to) {
            this.from = from;
            this.to = to;
        }

        @Parameterized.Parameters(name = "перенос из {0} в {1}")
        public static Object[][] data() {
            return new Object[][]{
                    {0, 1},
                    {1, 0},
                    {2, 0},
            };
        }

        @Test
        @DisplayName("Изменение позиции ингридиента в списке")
        @Description("Проверка, что метод moveIngredient(from, to) корректно меняет позицию ингредиента в списке")
        public void moveIngredientReordersList() {
            Burger burger = new Burger();
            Ingredient first = Mockito.mock(Ingredient.class);
            Ingredient second = Mockito.mock(Ingredient.class);
            Ingredient third = Mockito.mock(Ingredient.class);
            burger.addIngredient(first);
            burger.addIngredient(second);
            burger.addIngredient(third);

            burger.moveIngredient(from, to);

            List<Ingredient> list = burger.ingredients;
            Ingredient moved = list.get(to);

            for (int i = 0; i < list.size(); i++) {
                Ingredient expected = (i == to) ? null : list.get(i);
                assertNotEquals("элемент должен быть только на новой позиции",
                        moved, expected);
            }

            assertEquals(3, list.size());
        }
    }



    @Test
    @DisplayName("Корректный чек")
    @Description("Проверка , что чек составлен верно")
    public void getReceiptBuildsCorrectReceipt() {
        when(bun.getName()).thenReturn("black bun");
        when(ingredient.getType()).thenReturn(IngredientType.FILLING);
        when(ingredient.getName()).thenReturn("cutlet");
        when(bun.getPrice()).thenReturn(100F);
        when(ingredient.getPrice()).thenReturn(50F);

        String receipt = burger.getReceipt();

        String expected = String.format("(==== black bun ====)%n" +
                "= filling cutlet =%n" +
                "(==== black bun ====)%n" +
                "%nPrice: 250,000000%n");
        assertEquals("чек собран неверно", expected, receipt);
    }

    @Test
    @DisplayName("Написание в нижнем регистре")
    @Description("Проверка напсания типа ингридиента в нижнем регистре")
    public void getReceiptWritesTypeInLowerCase() {
        when(bun.getName()).thenReturn("white bun");
        when(ingredient.getType()).thenReturn(IngredientType.SAUCE);
        when(ingredient.getName()).thenReturn("mayo");
        when(bun.getPrice()).thenReturn(50F);
        when(ingredient.getPrice()).thenReturn(20F);

        String receipt = burger.getReceipt();

        assertTrue("тип ингредиента должен быть в нижнем регистре",
                receipt.contains("= sauce mayo ="));
        assertFalse("нельзя выводить SAUCE заглавными",
                receipt.contains("SAUCE"));
    }
}
