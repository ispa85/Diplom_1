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
    @Description("Проверяет, что добавленный ингредиент попал в список")
    public void addIngredientAddsToList() {
        assertTrue("добавленный ингредиент должен попасть в список",
                burger.ingredients.contains(ingredient));
    }

    @Test
    @DisplayName("Удаление ингредиента")
    @Description("Проверяет, что removeIngredient удаляет элемент по переданному индексу (в данном случае 0)")
    public void removeIngredientRemovesByIndex() {
        burger.removeIngredient(0);
        assertFalse("после удаления список не должен содержать ингредиент",
                burger.ingredients.contains(ingredient));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    @DisplayName("Удаление ингредиента с некорректным индексом")
    @Description("Проверка удаления ингредиента с некорректным индексом")
    public void removeIngredientWithWrongIndexThrows() {
        burger.removeIngredient(5);
    }

    @Test
    @DisplayName("Расчет стоимости")
    @Description("Проверка расчета стоимости: две булочки + один ингредиент")
    public void getPriceReturnsBunPriceTimesTwoPlusIngredients() {
        when(bun.getPrice()).thenReturn(100F);
        when(ingredient.getPrice()).thenReturn(50F);

        // булочка сверху и снизу (100 * 2) + один ингредиент (50)
        assertEquals("цена считается неверно", 250F, burger.getPrice(), 0.001F);
    }

    @Test
    @DisplayName("Цена булочки запрашивается один раз")
    @Description("Проверяет, что getPrice обращается к цене булочки ровно один раз")
    public void getPriceQueriesBunPriceOnce() {
        when(bun.getPrice()).thenReturn(100F);
        when(ingredient.getPrice()).thenReturn(50F);

        burger.getPrice();

        verify(bun, times(1)).getPrice();
    }

    @Test
    @DisplayName("Цена ингредиента запрашивается один раз")
    @Description("Проверяет, что getPrice обращается к цене каждого ингредиента ровно один раз")
    public void getPriceQueriesIngredientPriceOnce() {
        when(bun.getPrice()).thenReturn(100F);
        when(ingredient.getPrice()).thenReturn(50F);

        burger.getPrice();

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

        private Burger burger;
        private final Ingredient[] initial = new Ingredient[3];

        @Before
        public void setUp() {
            burger = new Burger();
            for (int i = 0; i < 3; i++) {
                initial[i] = Mockito.mock(Ingredient.class);
                burger.addIngredient(initial[i]);
            }
        }

        @Test
        @DisplayName("Перенос ингредиента на новую позицию")
        @Description("Проверяет, что moveIngredient(from, to) помещает элемент с позиции from на позицию to")
        public void moveIngredientMovesToNewPosition() {
            burger.moveIngredient(from, to);
            assertSame("элемент с позиции from должен оказаться на позиции to",
                    initial[from], burger.ingredients.get(to));
        }

        @Test
        @DisplayName("Количество ингредиентов не меняется")
        @Description("Проверяет, что moveIngredient не добавляет и не удаляет элементы из списка")
        public void moveIngredientKeepsListSize() {
            burger.moveIngredient(from, to);
            assertEquals("размер списка не должен меняться", 3, burger.ingredients.size());
        }
    }

    @Test
    @DisplayName("Корректный чек")
    @Description("Проверка, что чек составлен верно")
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
    @DisplayName("Написание типа ингредиента в нижнем регистре")
    @Description("Проверка написания типа ингредиента в нижнем регистре")
    public void getReceiptWritesTypeInLowerCase() {
        when(bun.getName()).thenReturn("white bun");
        when(ingredient.getType()).thenReturn(IngredientType.SAUCE);
        when(ingredient.getName()).thenReturn("mayo");
        when(bun.getPrice()).thenReturn(50F);
        when(ingredient.getPrice()).thenReturn(20F);

        String receipt = burger.getReceipt();

        assertTrue("тип ингредиента должен быть в нижнем регистре",
                receipt.contains("= sauce mayo ="));
    }

    @Test
    @DisplayName("Тип ингредиента не пишется заглавными")
    @Description("Проверяет, что SAUCE не попадает в чек в верхнем регистре")
    public void getReceiptDoesNotWriteTypeInUpperCase() {
        when(bun.getName()).thenReturn("white bun");
        when(ingredient.getType()).thenReturn(IngredientType.SAUCE);
        when(ingredient.getName()).thenReturn("mayo");
        when(bun.getPrice()).thenReturn(50F);
        when(ingredient.getPrice()).thenReturn(20F);

        String receipt = burger.getReceipt();

        assertFalse("нельзя выводить SAUCE заглавными",
                receipt.contains("SAUCE"));
    }
}
