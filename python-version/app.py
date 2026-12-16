"""HW9 alternate implementation: Flask + PostgreSQL."""
import os
import secrets
import string
from flask import Flask, render_template
import psycopg2

app = Flask(__name__)


def get_random_string():
    return ''.join(secrets.choice(string.ascii_letters + string.digits) for _ in range(20))


@app.get('/')
def index():
    return '<p>Python on Railway: <a href="/database">View database</a></p>'


@app.get('/database')
def database():
    with psycopg2.connect(os.environ['DATABASE_URL']) as connection:
        with connection.cursor() as cursor:
            cursor.execute('CREATE TABLE IF NOT EXISTS python_timestamp_and_random_string '
                           '(tick timestamp, random_string varchar(50))')
            value = get_random_string()
            cursor.execute('INSERT INTO python_timestamp_and_random_string '
                           '(tick, random_string) VALUES (now(), %s)', (value,))
            cursor.execute('SELECT tick, random_string FROM python_timestamp_and_random_string '
                           'ORDER BY tick DESC, random_string')
            records = cursor.fetchall()
    print('Davis Garman | Python GET /database | inserted timestamp and random string: ' + value, flush=True)
    return render_template('database.html', records=records)
