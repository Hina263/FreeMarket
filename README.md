# FreeMarket - フリーマーケットシステム

## 本制作の前提と背景
今回の制作では、あえて要件定義やペルソナ設計、GitHubへの途中経過の投稿、既存アプリのリサーチなどを行わずに開発を進めました。
それらの工程を省いた場合、どのような問題が発生するのか、またどれほど時間効率に影響するのかを検証することが目的です。

### 検証の結果（発生した問題）

**要件定義を行わなかったこと**
MVP が定まらず、開発途中で「あの機能も追加しよう」「これも必要かもしれない」と仕様が揺れ続けました。その結果、方向性がぶれ、効率的な開発ができませんでした。

**ペルソナ設計をしなかったこと**
ターゲットが曖昧になり、「とりあえず自分が分かればいい」という思考に陥ってしまいました。これはユーザー視点を欠いた危険な状態であると実感しました。

**GitHub で進捗管理を行わなかったこと**
バグが発生した際に原因特定に時間がかかりました。別プロジェクトと並行していたこともあり、「どこまで実装したか」を思い出す作業から始めることになり、無駄な時間が発生しました。

**既存アプリのリサーチを行わなかったこと**
差別化ができず、フォロー・フォロワー機能や5段階評価など、既存アプリでは一般的な機能すら実装できていないことに気づきました。その結果、下位互換のようなアプリになってしまう危険性を実感しました。

---

Spring Boot で構築された Web ベースのフリーマーケット（個人間取引）アプリケーションです。出品・購入・管理機能を提供します。

## 技術スタック

- **Java 17**
- **Spring Boot 3.5.7**
- **Spring Security**（認証・認可）
- **Spring Data JPA**（PostgreSQL）
- **Thymeleaf**（サーバーサイドレンダリング）
- **Stripe**（決済）
- **Cloudinary**（画像アップロード）

## 主な機能

### 一般ユーザー
- ユーザー登録・ログイン
- 商品一覧・検索・詳細表示
- 商品出品
- 購入（Stripe決済）
- マイページ（出品中・注文・売上・お気に入り・レビュー）
- お気に入り登録
- レビュー投稿
- お問い合わせ
- チャット

### 管理者
- ダッシュボード
- 商品管理（削除など）
- ユーザー管理（ロック・解除）
- BAN ユーザー管理
- お問い合わせ一覧
- 統計情報・CSV エクスポート

## 必要環境

- Java 17 以上
- Maven 3.6 以上
- PostgreSQL 12 以上

## セットアップ

### 1. PostgreSQL の準備

```bash
# データベース作成
createdb FreeMarket_db
```

### 2. アプリケーション設定

`src/main/resources/application.properties` を編集し、環境に合わせて以下を設定してください。

```properties
# データベース接続
spring.datasource.url=jdbc:postgresql://localhost:5432/FreeMarket_db
spring.datasource.username=postgres
spring.datasource.password=postgres

# Cloudinary（画像アップロード用）
cloudinary.cloud-name=your-cloud-name
cloudinary.api-key=your-api-key
cloudinary.api-secret=your-api-secret

# Stripe（決済用）
stripe.public.key=pk_test_xxxxx
stripe.api.secretKey=sk_test_xxxxx
```

> **注意**: 本番環境では `.env` や環境変数で秘密情報を管理してください。`application.properties` に直接記載しないことを推奨します。

### 3. ビルド・起動

```bash
# ビルド
mvn clean install

# 起動
mvn spring-boot:run
```

アプリケーションは http://localhost:8080 で起動します。

## 初期データ（開発用）

`data.sql` により以下のテストアカウントが登録されます（※ 初回起動時や H2 使用時など、設定により実行されます）。

| ロール | メールアドレス | パスワード |
|--------|----------------|------------|
| 出品者 | sellerA@example.com | password |
| 購入者 | buyerB@example.com | password |
| 管理者 | adminC@example.com | adminpass |

## 主な URL

| パス | 説明 |
|------|------|
| `/login` | ログイン |
| `/register` | 新規登録 |
| `/items/list` | 商品一覧 |
| `/items/new` | 商品出品 |
| `/items/{id}` | 商品詳細 |
| `/user` | マイページ |
| `/inquiry` | お問い合わせ |
| `/admin/dashboard` | 管理ダッシュボード（要 ADMIN） |

## プロジェクト構成

```
src/main/java/com/example/fleamarketsystem/
├── config/          # Security 設定など
├── controller/      # コントローラー
├── entity/          # JPA エンティティ
├── repository/      # データアクセス
└── service/         # ビジネスロジック
```

## ライセンス

デモプロジェクトとして提供されています。
