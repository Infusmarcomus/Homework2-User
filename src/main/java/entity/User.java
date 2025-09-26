package entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;



// Создаю класс и приватные поля
@Entity  // указывает что это сущность БД
@Table(name = "users")  //имя таблицы в БД
public class User {

    @Id  //
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // Автоинкремент// первичный ключ
    private Long id;

    @Column(name = "name", nullable = false, length = 100)  // Настройки поля, можно и без длины
    private String name;

    @Column(name = "email", unique = true, nullable = false, length = 150)
    private String email;

    @Column(name = "age")
    private Integer age;

    @Column(name = "created_at")
    private LocalDateTime created_at;

    // Создаю конструкторы для user
    public User() {
    }

    //id не указываю т.к стандартная практика что id генерируется системой или БД
    public User(String name, String email, Integer age) {
        this.name = name;
        this.email = email;
        this.age = age;
        this.created_at = LocalDateTime.now();
    }

    // Создаю геттеры и сеттеры, т.к поля приватные, чтобы получать к ним доступ из других классов
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public LocalDateTime getCreated_at() {
        return created_at;
    }

    // Callback методы, непосредственно перед первым сохранением в базу(создается метка времени создания/сохранения)
    @PrePersist
    public void prePersist() {
        if (this.created_at == null) {
            this.created_at = LocalDateTime.now();  // автоустановка времени
        }
    }
            //Преобразовываю различные форматы к string
            @Override
            public String toString() {
                return String.format("User{id=%d, name='%s', email='%s', age=%d, created_at=%s}",
                        id, name, email, age, created_at);
            }
        }


