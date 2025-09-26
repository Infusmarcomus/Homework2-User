package dao;

import entity.User;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import java.util.List;
import java.util.Optional;

import static util.HibernateUtil.getSessionFactory;

//DAO (Data Access Object) - это "посредник" между программой и базой данных. Отделяет бизнес-логику от работы с БД
public class UserDAO {

    // CRUD для базы данных

    // CREATE - Создание нового пользователя\
    public Long saveUser(User user) {
        Transaction transaction = null;
        Session session = getSessionFactory().openSession();
        try {
            transaction = session.beginTransaction();

            user.prePersist();

            // сохраняю user , получаю его Id
            Long id = (Long) session.save(user);
            transaction.commit();

            System.out.println("Пользователь создан с ID: " + id);
            return id;

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("Ошибка при создании пользователя: " + e.getMessage());
            return null;
        } finally {
            session.close(); //всегда нужно закрывать сессию
        }
    }
    // READ - Получение пользователя по ID
    public Optional<User> getUserById(Long id) {
        Session session = getSessionFactory().openSession();

        try {
            User user = session.get(User.class, id);

            if (user != null) {
                System.out.println("Найден пользователь: " + user.getName());
            } else {
                System.out.println("Пользователь с ID " + id + " не найден");
            }

            return Optional.ofNullable(user);

        } catch (Exception e) {
            System.err.println("Ошибка при поиске пользователя: " + e.getMessage());
            return Optional.empty();
        } finally {
            session.close();
        }
    }

    // READ - Получение всех пользователей
    public List<User> getAllUsers() {
        Session session = getSessionFactory().openSession();

        try {
            // HQL запрос - аналог SQL, но работает с объектами, а не таблицами
            Query<User> query = session.createQuery("FROM User", User.class);
            List<User> users = query.getResultList();

            System.out.println("Найдено пользователей: " + users.size());
            return users;

        } catch (Exception e) {
            System.err.println("Ошибка при получении всех пользователей: " + e.getMessage());
            return List.of(); // Возвращаем пустой список
        } finally {
            session.close();
        }
    }

    // READ - Поиск пользователя по email
    public Optional<User> getUserByEmail(String email) {
        Session session = getSessionFactory().openSession();

        try {
            Query<User> query = session.createQuery("FROM User WHERE email = :email", User.class);
            query.setParameter("email", email);
            User user = query.uniqueResult();

            if (user != null) {
                System.out.println("Найден пользователь по email: " + user.getName());
            }

            return Optional.ofNullable(user);

        } catch (Exception e) {
            System.err.println("Ошибка при поиске по email: " + e.getMessage());
            return Optional.empty();
        } finally {
            session.close();
        }
    }

    // UPDATE - Обновление пользователя
    public boolean updateUser(User user) {
        Transaction transaction = null;
        Session session = getSessionFactory().openSession();

        try {
            transaction = session.beginTransaction();
            session.update(user);
            transaction.commit();

            System.out.println("Пользователь обновлен: " + user.getName());
            return true;

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("Ошибка при обновлении пользователя: " + e.getMessage());
            return false;
        } finally {
            session.close();
        }
    }

    // DELETE - Удаление пользователя по ID
    public boolean deleteUser(Long id) {
        Transaction transaction = null;
        Session session = getSessionFactory().openSession();

        try {
            transaction = session.beginTransaction();

            // Сначала находим пользователя
            User user = session.get(User.class, id);
            if (user == null) {
                System.out.println("Пользователь с ID " + id + " не найден");
                return false;
            }

            // Затем удаляем
            session.delete(user);
            transaction.commit();

            System.out.println("Пользователь удален: " + user.getName());
            return true;

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("Ошибка при удалении пользователя: " + e.getMessage());
            return false;
        } finally {
            session.close();
        }
    }

    // Дополнительные полезные методы

    // Проверка существования пользователя по email
    public boolean isEmailExists(String email) {
        Session session = getSessionFactory().openSession();

        try {
            Query<Long> query = session.createQuery("SELECT COUNT(*) FROM User WHERE email = :email", Long.class);
            query.setParameter("email", email);
            Long count = query.uniqueResult();

            return count > 0;

        } catch (Exception e) {
            System.err.println("Ошибка при проверке email: " + e.getMessage());
            return false;
        } finally {
            session.close();
        }
    }

    // Получение количества пользователей
    public long getUserCount() {
        Session session = getSessionFactory().openSession();

        try {
            Query<Long> query = session.createQuery("SELECT COUNT(*) FROM User", Long.class);
            return query.uniqueResult();

        } catch (Exception e) {
            System.err.println("Ошибка при подсчете пользователей: " + e.getMessage());
            return 0;
        } finally {
            session.close();
        }
    }

    // Поиск пользователей по имени (частичное совпадение)
    public List<User> findUsersByName(String name) {
        Session session = getSessionFactory().openSession();

        try {
            Query<User> query = session.createQuery("FROM User WHERE name LIKE :name", User.class);
            query.setParameter("name", "%" + name + "%");
            return query.getResultList();

        } catch (Exception e) {
            System.err.println("Ошибка при поиске по имени: " + e.getMessage());
            return List.of();
        } finally {
            session.close();
        }
    }
}