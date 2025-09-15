from flask import Blueprint, render_template, request, redirect, url_for, flash
from . import db
from .models import Book, Member, Loan
from datetime import datetime, timedelta

bp = Blueprint('main', __name__)


@bp.route('/')
def index():
    return redirect(url_for('main.list_books'))


@bp.route('/books')
def list_books():
    q = request.args.get('q', '').strip()
    query = Book.query
    if q:
        like = f"%{q}%"
        query = query.filter((Book.title.ilike(like)) | (Book.author.ilike(like)) | (Book.isbn.ilike(like)))
    books = query.order_by(Book.title.asc()).all()
    return render_template('books/list.html', books=books, q=q)


@bp.route('/books/new', methods=['GET', 'POST'])
def new_book():
    if request.method == 'POST':
        title = request.form['title']
        author = request.form['author']
        isbn = request.form['isbn']
        total = int(request.form.get('total_copies', 1))
        book = Book(title=title, author=author, isbn=isbn, total_copies=total, available_copies=total)
        db.session.add(book)
        db.session.commit()
        flash('Book added', 'success')
        return redirect(url_for('main.list_books'))
    return render_template('books/form.html', book=None)


@bp.route('/books/<int:book_id>/edit', methods=['GET', 'POST'])
def edit_book(book_id):
    book = Book.query.get_or_404(book_id)
    if request.method == 'POST':
        book.title = request.form['title']
        book.author = request.form['author']
        book.isbn = request.form['isbn']
        total = int(request.form.get('total_copies', book.total_copies))
        delta = total - book.total_copies
        book.total_copies = total
        book.available_copies = max(0, book.available_copies + delta)
        db.session.commit()
        flash('Book updated', 'success')
        return redirect(url_for('main.list_books'))
    return render_template('books/form.html', book=book)


@bp.route('/books/<int:book_id>/delete', methods=['POST'])
def delete_book(book_id):
    book = Book.query.get_or_404(book_id)
    if book.loans and any(l.return_date is None for l in book.loans):
        flash('Cannot delete: book currently on loan', 'error')
        return redirect(url_for('main.list_books'))
    db.session.delete(book)
    db.session.commit()
    flash('Book deleted', 'success')
    return redirect(url_for('main.list_books'))


@bp.route('/members')
def list_members():
    members = Member.query.order_by(Member.name.asc()).all()
    return render_template('members/list.html', members=members)


@bp.route('/members/new', methods=['GET', 'POST'])
def new_member():
    if request.method == 'POST':
        member = Member(name=request.form['name'], email=request.form['email'])
        db.session.add(member)
        db.session.commit()
        flash('Member added', 'success')
        return redirect(url_for('main.list_members'))
    return render_template('members/form.html', member=None)


@bp.route('/members/<int:member_id>/edit', methods=['GET', 'POST'])
def edit_member(member_id):
    member = Member.query.get_or_404(member_id)
    if request.method == 'POST':
        member.name = request.form['name']
        member.email = request.form['email']
        db.session.commit()
        flash('Member updated', 'success')
        return redirect(url_for('main.list_members'))
    return render_template('members/form.html', member=member)


@bp.route('/members/<int:member_id>/delete', methods=['POST'])
def delete_member(member_id):
    member = Member.query.get_or_404(member_id)
    if member.loans and any(l.return_date is None for l in member.loans):
        flash('Cannot delete: member has active loan', 'error')
        return redirect(url_for('main.list_members'))
    db.session.delete(member)
    db.session.commit()
    flash('Member deleted', 'success')
    return redirect(url_for('main.list_members'))


@bp.route('/loans')
def list_loans():
    loans = Loan.query.order_by(Loan.loan_date.desc()).all()
    return render_template('loans/list.html', loans=loans)


@bp.route('/loans/new', methods=['GET', 'POST'])
def new_loan():
    if request.method == 'POST':
        book_id = int(request.form['book_id'])
        member_id = int(request.form['member_id'])
        book = Book.query.get_or_404(book_id)
        if book.available_copies <= 0:
            flash('No copies available', 'error')
            return redirect(url_for('main.new_loan'))
        due_days = int(request.form.get('due_days', 14))
        loan = Loan(
            book_id=book_id,
            member_id=member_id,
            loan_date=datetime.utcnow(),
            due_date=datetime.utcnow() + timedelta(days=due_days),
        )
        book.available_copies -= 1
        db.session.add(loan)
        db.session.commit()
        flash('Loan created', 'success')
        return redirect(url_for('main.list_loans'))
    books = Book.query.order_by(Book.title.asc()).all()
    members = Member.query.order_by(Member.name.asc()).all()
    return render_template('loans/form.html', books=books, members=members)


@bp.route('/loans/<int:loan_id>/return', methods=['POST'])
def return_loan(loan_id):
    loan = Loan.query.get_or_404(loan_id)
    if loan.return_date is None:
        loan.return_date = datetime.utcnow()
        loan.book.available_copies += 1
        db.session.commit()
        flash('Book returned', 'success')
    return redirect(url_for('main.list_loans'))

