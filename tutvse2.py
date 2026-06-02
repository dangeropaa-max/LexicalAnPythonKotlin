# =====================================================
# БОЛЬШОЙ ПРИМЕР №1: РАЗЛИЧНЫЕ КОНСТРУКЦИИ PYTHON
# =====================================================

# ---------- 1. ПЕРЕМЕННЫЕ И ТИПЫ ДАННЫХ ----------
name = "Alice"
age = 25
height = 1.75
is_student = True
nothing = None

# ---------- 2. ВСЕ ТИПЫ ЧИСЕЛ ----------
int_dec = 42
int_hex = 0xFF
int_oct = 0o777
int_bin = 0b1010
int_long = 9_223_372_036_854_775_807
int_negative = -100

float_normal = 3.14159
float_zero = 0.0
float_no_int = .5
float_no_frac = 10.0
float_exp = 1.5e-3
float_neg_exp = 2e-10

imaginary1 = 5j
imaginary2 = 3.14j
imaginary3 = 1e3j
imaginary4 = 0j

complex_num = 3 + 4j
complex_negative = -2 + 1.5j

# ---------- 3. СТРОКОВЫЕ ЛИТЕРАЛЫ ----------
single_quoted = 'Hello'
double_quoted = "World"
escaped = "It\'s a \"nice\" day"
multiline_single = '''First line
Second line
Third line'''
multiline_double = """Also multi
line string"""
empty_string = ""
unicode_string = "Привет мир! 🌍"

# ---------- 4. ОПЕРАТОРЫ ----------
# Арифметические
a = 10 + 5 - 3 * 2 / 4
b = 17 // 4
c = 17 % 5
d = 2 ** 10

# Сравнения
x = 10
y = 20
eq = x == y
ne = x != y
lt = x < y
le = x <= y
gt = x > y
ge = x >= y

# Логические
log_and = True and False
log_or = True or False
log_not = not True

# Присваивания с операцией
z = 5
z += 3
z -= 2
z *= 4
z /= 2
z //= 3
z %= 2
z **= 3

# Битовые
bits = 0b1100
bit_and = bits & 0b1010
bit_or = bits | 0b0011
bit_xor = bits ^ 0b1111
bit_not = ~bits
bit_lshift = bits << 2
bit_rshift = bits >> 1

# ---------- 5. УСЛОВНЫЕ КОНСТРУКЦИИ ----------
def check_number(n):
    if n > 0:
        return "positive"
    elif n < 0:
        return "negative"
    else:
        return "zero"

# Тернарный оператор
result = "even" if x % 2 == 0 else "odd"

# ---------- 6. ЦИКЛЫ ----------
# For loop
sum = 0
for i in range(10):
    sum += i

# While loop
count = 0
while count < 5:
    count += 1

# Break и continue
for i in range(10):
    if i == 3:
        continue
    if i == 7:
        break
    print(i)

# ---------- 7. ФУНКЦИИ ----------
def factorial(n):
    if n <= 1:
        return 1
    return n * factorial(n - 1)

def greet(name, greeting="Hello"):
    return f"{greeting}, {name}!"

# Lambda
square = lambda x: x ** 2

# ---------- 8. КЛАССЫ ----------
class Person:
    def __init__(self, name, age):
        self.name = name
        self.age = age

    def introduce(self):
        return f"My name is {self.name}, I am {self.age} years old"

    @staticmethod
    def is_adult(age):
        return age >= 18

# ---------- 9. РАБОТА СО СПИСКАМИ И СЛОВАРЯМИ ----------
numbers = [1, 2, 3, 4, 5]
numbers.append(6)
first = numbers[0]
last = numbers[-1]
slice = numbers[1:4]

person_dict = {
    "name": "Alice",
    "age": 25,
    "city": "Moscow"
}
name_value = person_dict["name"]
keys = person_dict.keys()

# Генераторы списков
squares = [x**2 for x in range(10)]
evens = [x for x in range(20) if x % 2 == 0]

# ---------- 10. ИСКЛЮЧЕНИЯ ----------
try:
    result = 10 / 2
except ZeroDivisionError:
    result = None
finally:
    print("Done")

# ---------- 11. RANGE ----------
range1 = range(10)
range2 = range(5, 10)
range3 = range(0, 10, 2)

# ---------- 12. СОСТАВНЫЕ ПРИСВАИВАНИЯ ----------
a, b = 10, 20
a, b = b, a

# ---------- 13. BOOLEAN ОПЕРАЦИИ ----------
is_true = x > y and y < 100
is_false = x < y or y > 200
is_not = not is_false

# ---------- 14. КОММЕНТАРИИ И ОТСТУПЫ ----------
# Это однострочный комментарий

def nested_example():
    if True:
        if True:
            if True:
                return 42
    return 0

# ---------- 15. ИТОГИ ----------
print("All features tested successfully!")
print(f"Factorial of 5: {factorial(5)}")
print(f"Square: {square(10)}")