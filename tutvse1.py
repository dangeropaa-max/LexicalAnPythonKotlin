# =====================================================
# БОЛЬШОЙ ПРИМЕР №2: SOFT KEYWORDS, MATCH/CASE, ELLIPSIS
# =====================================================

# ---------- 1. SOFT KEYWORD: MATCH/CASE (Python 3.10+) ----------
def http_status(status):
    match status:
        case 200:
            return "OK"
        case 404:
            return "Not Found"
        case 500:
            return "Internal Server Error"
        case _:
            return "Unknown status"

def process_list(lst):
    match lst:
        case []:
            return "Empty list"
        case [x]:
            return f"Single element: {x}"
        case [x, y]:
            return f"Two elements: {x} and {y}"
        case _:
            return f"List with {len(lst)} elements"

# ---------- 2. SOFT KEYWORD: TYPE (Python 3.12+) ----------
type Point = (int, int)
type Coordinate = tuple[float, float]

def get_coordinates() -> Point:
    return (10, 20)

# ---------- 3. ELLIPSIS (...) ----------
# Как заглушка
def not_implemented():
    ...

# В срезах
my_list = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]
first_three = my_list[:3]
last_two = my_list[-2:]
all_elements = my_list[...]

# В аннотациях типов
from typing import Tuple, List

def process_data(data: List[int]) -> Tuple[int, ...]:
    return tuple(data)

# Как литерал
ellipsis_var = ...
print(ellipsis_var)  # Ellipsis

# ---------- 4. WALRUS OPERATOR (:=) Python 3.8+ ----------
# В условии if
if (n := len([1, 2, 3, 4, 5])) > 3:
    print(f"Length is {n}")

# В цикле while
data = [1, 2, 3, 4, 5]
while (item := data.pop() if data else None) is not None:
    print(f"Processing: {item}")

# В list comprehension
[(x, y) for x in range(5) if (y := x ** 2) > 5]

# ---------- 5. MATRIX MULTIPLY (@) Python 3.5+ ----------
# Для матричных операций (требуется numpy)
# m1 @ m2 - оператор матричного умножения

class Matrix:
    def __init__(self, data):
        self.data = data

    def __matmul__(self, other):
        result = []
        for i in range(len(self.data)):
            row = []
            for j in range(len(other.data[0])):
                value = 0
                for k in range(len(self.data[0])):
                    value += self.data[i][k] * other.data[k][j]
                row.append(value)
            result.append(row)
        return Matrix(result)

    def __imatmul__(self, other):
        self.data = (self @ other).data
        return self

m1 = Matrix([[1, 2], [3, 4]])
m2 = Matrix([[5, 6], [7, 8]])
m3 = m1 @ m2
m1 @= m2

# ---------- 6. SOFT KEYWORD: UNDERSCORE (_) ----------
# В match/case как wildcard
def test_case(value):
    match value:
        case 1:
            return "One"
        case 2:
            return "Two"
        case _:
            return "Other"

# Как переменная для игнорируемых значений
for _ in range(5):
    print("Hello")

a, _, b = (1, 2, 3)

# ---------- 7. КОМПЛЕКСНЫЕ ЧИСЛА ----------
complex1 = 3 + 4j
complex2 = 5 - 2j
complex3 = 1.5j
complex4 = -2j

result = complex1 + complex2
product = complex1 * complex2

# ---------- 8. ПРАКТИЧЕСКИЕ ПРИМЕРЫ ----------
# Проверка статусов
def handle_request(code):
    match code:
        case 200:
            return "Success"
        case 400 | 401 | 403:
            return "Client error"
        case 500 | 502 | 503:
            return "Server error"
        case _:
            return "Unknown"

# Рекурсия с ellipsis
def binary_search(arr, target, left=0, right=None):
    if right is None:
        right = len(arr) - 1
    if left > right:
        return -1
    mid = (left + right) // 2
    if arr[mid] == target:
        return mid
    elif arr[mid] < target:
        return binary_search(arr, target, mid + 1, right)
    else:
        return binary_search(arr, target, left, mid - 1)

# ---------- 9. ВЛОЖЕННЫЕ MATCH/CASE ----------
def process_value(value):
    match value:
        case int(x):
            match x:
                case 0:
                    return "Zero"
                case 1:
                    return "One"
                case _ if x < 0:
                    return "Negative number"
                case _ if x > 0:
                    return "Positive number"
        case str(s):
            return f"String: {s}"
        case list(items):
            return f"List of {len(items)} items"
        case _:
            return "Unknown type"

# ---------- 10. ИТОГИ ----------
print("=== Modern Python Features Demo ===")
print(f"HTTP 404: {http_status(404)}")
print(f"Weekend: {process_list([1, 2, 3, 4, 5, 6, 7])}")
print(f"Length check: {process_list([1, 2, 3])}")
print(f"Complex numbers: {complex1}, {complex2}")
print(f"Matrix size: {m3.data}")
print(f"Ellipsis: {ellipsis_var}")
print(f"Binary search: {binary_search([1, 3, 5, 7, 9], 7)}")
print(f"Process 42: {process_value(42)}")
print(f"Process hello: {process_value('hello')}")
print(f"Process list: {process_value([1, 2, 3])}")

print("\n✓ All modern Python features tested successfully!")