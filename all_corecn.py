# =====================================================
# ВСЕ КОРРЕКТНЫЕ ЛЕКСИЧЕСКИЕ КОНСТРУКЦИИ PYTHON
# =====================================================

# ========== 1. КОММЕНТАРИИ ==========
# Это однострочный комментарий
x = 1  # Комментарий после кода

# ========== 2. ИДЕНТИФИКАТОРЫ ==========
name = "Alice"
Name = "Bob"
_name = "private"
name123 = "valid"
_123 = "starts with underscore"
__init__ = "dunder"
__private = "class private"
valid_identifier = 42
long_identifier_name_with_underscores = 100

# ========== 3. КЛЮЧЕВЫЕ СЛОВА ==========
import sys
from math import pi
as alias = 10

class MyClass:
    def __init__(self, value):
        self.value = value

    def method(self):
        if True:
            return self.value
        elif False:
            pass
        else:
            return None

def test_function():
    global x
    lambda y: y * 2

for i in range(5):
    if i == 2:
        continue
    if i == 4:
        break
    print(i)

while False:
    pass

try:
    result = 10 / 2
except ZeroDivisionError:
    result = None
finally:
    print("done")

with open('file.txt') as f:
    data = f.read()

async def async_func():
    await asyncio.sleep(1)

yield from [1, 2, 3]

assert True, "OK"
del x

# ========== 4. SOFT KEYWORDS ==========
# match/case (Python 3.10+)
def http_status(code):
    match code:
        case 200:
            return "OK"
        case 404:
            return "Not Found"
        case 500:
            return "Server Error"
        case _:
            return "Unknown"

# type soft keyword (Python 3.12+)
type Point = (int, int)

# ========== 5. ЧИСЛОВЫЕ ЛИТЕРАЛЫ ==========
# Десятичные целые
dec1 = 0
dec2 = 42
dec3 = 1234567890
dec4 = 1_000_000
dec5 = 9_223_372_036_854_775_807
dec6 = 100
dec7 = 255

# Шестнадцатеричные
hex1 = 0xFF
hex2 = 0xDEAD_BEEF
hex3 = 0xdead_beef
hex4 = 0x1a2b3c
hex5 = 0x0


# Восьмеричные
oct1 = 0o777
oct2 = 0o755
oct3 = 0o1234567
oct4 = 0o0


# Двоичные
bin1 = 0b1010
bin2 = 0b1111_0000
bin3 = 0b0


# С плавающей точкой
float1 = 3.14159
float2 = 0.5
float3 = .5
float4 = 10.0
float5 = 0.0
float6 = 96_485.332_123
float7 = 3.14_15_93

# С экспонентой
exp1 = 1.5e-3
exp2 = 2E+10
exp3 = 1e3
exp4 = 0e0
exp5 = 6.022e23
exp6 = .5e-2
exp7 = 10e3
exp8 = 1_2_3.4_5_6e-1_0

# Мнимые числа (IMAGINARY)
img1 = 5j
img2 = 3.14j
img3 = 10.0j
img4 = .001j
img5 = 1e100j
img6 = 0j
img7 = 3.14J
img8 = 1_2j
img9 = 1.5e-3j

# Комплексные числа (NUMBER + PLUS/MINUS + IMAGINARY)
c1 = 3 + 4j
c2 = 5 - 2j
c3 = -2 + 1.5j
c4 = 1_000 + 2_000j

# ========== 6. СТРОКОВЫЕ ЛИТЕРАЛЫ ==========
# Одинарные кавычки
s1 = 'hello'
s2 = 'It\'s Python'
s3 = ''
s4 = ' '
s5 = 'Hello\nWorld'
s6 = 'Tab\tHere'
s7 = 'Backslash\\'
s8 = 'Quote\"'

# Двойные кавычки
s9 = "world"
s10 = "She said \"Hi\""
s11 = ""
s12 = " "
s13 = "Line1\nLine2"
s14 = "Tab\tTab"

# Тройные одинарные
s15 = '''first line
second line
third line'''
s16 = ''''''
s17 = '''triple with "quotes" and 'apostrophes' inside'''

# Тройные двойные
s18 = """also multi
line string"""
s19 = """"""
s20 = """triple with 'quotes' and "quotes" inside"""

# Спецсимволы
escape1 = "\n\t\r\\\'\""
escape2 = "Backspace:\b"
escape3 = "Formfeed:\f"
escape4 = "Hex:\x41"
escape5 = "Hex:\x7a"
escape6 = "Unicode:\u0041"
escape7 = "Unicode:\u03b1"
escape8 = "Unicode:\U00000041"
escape9 = "Unicode:\U0001f40d"

# Unicode строки
unicode1 = "Привет мир!"
unicode2 = "こんにちは"
unicode3 = "안녕하세요"
unicode4 = "🐍 Python 🐍"

# ========== 7. ЭЛЛИПСИС ==========
ellipsis = ...

# В срезах
lst = [1, 2, 3, 4, 5]
first = lst[:3]
last = lst[-2:]
all_items = lst[...]
step = lst[::2]
reverse = lst[::-1]

# Как заглушка
def not_implemented():
    ...

# ========== 8. ОПЕРАТОРЫ ==========
# Арифметические
a = 10 + 5 - 3 * 2 / 4
b = 17 // 4
c = 17 % 5
d = 2 ** 10
e = +5
f = -10

# Сравнения
x = 10
y = 20
eq = x == y
ne = x != y
lt = x < y
le = x <= y
gt = x > y
ge = x >= y

# Присваивания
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
bits &= 0b1010
bits |= 0b0011
bits ^= 0b1111
bits <<= 2
bits >>= 1

bit_and = bits & 0b1010
bit_or = bits | 0b0011
bit_xor = bits ^ 0b1111
bit_not = ~bits
bit_lshift = bits << 2
bit_rshift = bits >> 1

# Логические
log_and = True and False
log_or = True or False
log_not = not True

# Принадлежности
arr = [1, 2, 3]
in_arr = 2 in arr
not_in = 5 not in arr

# Identity
is_true = x is y
is_not = x is not y

# Матричное умножение (оператор @)
class Matrix:
    def __matmul__(self, other):
        pass

# Моржовый оператор (:=)
if (n := len([1, 2, 3])) > 2:
    print(n)

# ========== 9. РАЗДЕЛИТЕЛИ ==========
# Скобки
paren = (1 + 2) * 3
bracket = [1, 2, 3]
brace = {1, 2, 3}

# Запятые
a, b, c = 1, 2, 3

# Точка
obj.method()

# Двоеточие
if True:
    pass

# Точка с запятой
x = 1; y = 2

# Стрелка (аннотации)
def func(x: int) -> str:
    return str(x)

# Символ @ (декораторы)
@staticmethod
def test():
    pass

# ========== 10. ОТСТУПЫ ==========
def level1():
    x = 1
    if x > 0:
        y = 2
        for i in range(3):
            z = i * 2
            if z > 2:
                print(z)
    return x

def deep_nesting():
    if True:
        if True:
            if True:
                if True:
                    return 42
    return 0

def with_empty_lines():
    a = 1

    b = 2

    c = 3
    return a + b + c

# ========== 11. ПУСТЫЕ СТРОКИ И ПРОБЕЛЫ ==========


# Пустая строка выше


x = 100

# Пробелы между токенами
result = 10 + 20 - 5 * 2

# ========== 12. РАБОТА СО СПИСКАМИ И СЛОВАРЯМИ ==========
numbers = [1, 2, 3, 4, 5]
numbers.append(6)
first = numbers[0]
last = numbers[-1]
slice_list = numbers[1:4]
step_list = numbers[::2]

person = {
    "name": "Alice",
    "age": 25,
    "city": "Moscow"
}
name_value = person["name"]

# Генераторы списков
squares = [x**2 for x in range(10)]
evens = [x for x in range(20) if x % 2 == 0]

# Генераторы словарей
square_dict = {x: x**2 for x in range(10)}

# Генераторы множеств
unique = {x for x in 'hello world' if x != ' '}

# Кортежи
point = (10, 20)
x_coord = point[0]
single_tuple = (1,)

# ========== 13. ФУНКЦИИ ==========
def factorial(n):
    if n <= 1:
        return 1
    return n * factorial(n - 1)

def greet(name, greeting="Hello"):
    return f"{greeting}, {name}!"

def add(a, b): return a + b

# Lambda
square = lambda x: x ** 2
add_lambda = lambda a, b: a + b

# ========== 14. КЛАССЫ ==========
class Person:
    class_var = "class variable"

    def __init__(self, name, age):
        self.name = name
        self.age = age

    def introduce(self):
        return f"My name is {self.name}, I am {self.age}"

    @staticmethod
    def is_adult(age):
        return age >= 18

    @classmethod
    def from_string(cls, data):
        name, age = data.split(',')
        return cls(name, int(age))

class Child(Person):
    def __init__(self, name, age, school):
        super().__init__(name, age)
        self.school = school

# ========== 15. ИСКЛЮЧЕНИЯ ==========
try:
    result = 10 / 2
except ZeroDivisionError:
    result = None
except Exception as e:
    print(f"Error: {e}")
else:
    print("Success")
finally:
    print("Cleanup")

# ========== 16. КОНТЕКСТНЫЕ МЕНЕДЖЕРЫ ==========
with open('file.txt', 'r') as f:
    content = f.read()

with open('in.txt', 'r') as infile, open('out.txt', 'w') as outfile:
    outfile.write(infile.read())

# ========== 17. ВСЕ ТИПЫ СКОБОК ==========
list_comp = [x for x in range(10)]
dict_comp = {k: v for k, v in [('a', 1), ('b', 2)]}
set_comp = {x for x in range(10)}
tuple_expr = (x for x in range(10))
parentheses = (1 + 2) * 3

# ========== 18. ОБЪЕДИНЕНИЕ ВСЕГО ==========
def process_data(data):
    result = []
    match data:
        case int(x):
            for i in range(x):
                result.append(i ** 2)
        case list(items):
            for item in items:
                if isinstance(item, int):
                    result.append(item * 2)
                elif isinstance(item, str):
                    result.append(item.upper())
                else:
                    continue
        case _:
            return Ellipsis

    return result if result else ...

# Вызов всех функций
if __name__ == "__main__":
    p = Person("Alice", 25)
    print(p.introduce())
    print(square(10))
    print(process_data(5))
    print(process_data([1, 2, "three", 4]))
    print(factorial(5))

    # Комплексные числа
    c = 3 + 4j
    print(f"Complex: {c}")

    # Ellipsis
    print(f"Ellipsis: {...}")

    print("\n✓ Все корректные конструкции протестированы успешно!")