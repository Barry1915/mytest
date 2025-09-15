from . import db
from .models import Book, Member


def seed_data():
    if Book.query.first():
        return
    books = [
        Book(title='深入理解计算机系统', author='Randal E. Bryant', isbn='9787111544937', total_copies=3, available_copies=3),
        Book(title='Python编程:从入门到实践', author='Eric Matthes', isbn='9781593279288', total_copies=5, available_copies=5),
        Book(title='Clean Code', author='Robert C. Martin', isbn='9780132350884', total_copies=2, available_copies=2),
    ]
    members = [
        Member(name='张三', email='zhangsan@example.com'),
        Member(name='李四', email='lisi@example.com'),
    ]
    for b in books:
        db.session.add(b)
    for m in members:
        db.session.add(m)
    db.session.commit()

