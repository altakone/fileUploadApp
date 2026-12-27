# fileApp

Kullanıcıların dosya yükleyip indirebildiği Spring Boot + PostgreSQL API'si.

## Docker ile çalıştırma

Gereken tek şey [Docker](https://www.docker.com/products/docker-desktop/); Java veya PostgreSQL kurmaya gerek yok.

```bash
docker compose up --build
```

API `http://localhost:8080` adresinde açılır. İlk derleme bağımlılıkları indirdiği için daha uzun sürer.

| İşlem | Komut |
| --- | --- |
| Durdur | `docker compose down` |
| Durdur ve tüm verileri sil | `docker compose down -v` |

Veritabanı ve yüklenen dosyalar Docker volume'larında saklanır, `down` ile silinmez.

### Ayarlar (isteğe bağlı)

Şifreyi veya portu değiştirmek için `.env.example` dosyasını `.env` olarak kopyalayıp düzenleyin.
8080 portu doluysa `APP_PORT` değerini değiştirin.

Veritabanı adı, kullanıcısı ve şifresi yalnızca ilk çalıştırmada oluşturulur. Sonradan
değiştirirseniz `docker compose down -v` ile sıfırlamanız gerekir (veriler silinir).

## API

`/auth/register` ve `/auth/login` dışındaki isteklerde `Authorization: Bearer <token>` başlığı gerekir.

| Metot | Yol | Açıklama |
| --- | --- | --- |
| POST | `/auth/register` | Kayıt (`username`: 3-30, `password`: en az 8 karakter) |
| POST | `/auth/login` | Giriş |
| POST | `/auth/logout` | Çıkış |
| POST | `/files/upload` | Dosya yükleme (form-data: `file`, `filename`) |
| GET | `/files` | Dosyaları listeleme (`page`, `size`, `sort`) |
| GET | `/files/{id}` | Dosya indirme |
| DELETE | `/files/{id}` | Dosya silme |

```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"ali","password":"sifre1234"}'
```
