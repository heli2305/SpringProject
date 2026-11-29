IF DB_ID('SpringProjectDB') IS NULL
BEGIN
    CREATE DATABASE SpringProjectDB;
END
GO

USE SpringProjectDB;
GO

IF OBJECT_ID('dbo.users', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.users (
        id INT IDENTITY(1,1) PRIMARY KEY,
        email NVARCHAR(255) NOT NULL UNIQUE,
        username NVARCHAR(255) NOT NULL UNIQUE,
        fullname NVARCHAR(255) NULL,
        password NVARCHAR(255) NOT NULL,
        avatar NVARCHAR(500) NULL,
        roleid INT NOT NULL DEFAULT 5,
        phone NVARCHAR(50) NULL,
        createddate DATE NULL,
        status INT NOT NULL DEFAULT 1,
        otp NVARCHAR(10) NULL,
        otp_expiry DATETIME2 NULL
    );
END
GO

IF NOT EXISTS (SELECT 1 FROM dbo.users WHERE username = 'admin')
BEGIN
    INSERT INTO dbo.users (email, username, fullname, password, avatar, roleid, phone, createddate, status)
    VALUES ('admin@gmail.com', 'admin', N'Quản trị viên', '$2a$10$PXHjIrtBimozNAd25WYr1OZzyyegP6wsGVhzhV2mTZbjkMqc1GRPa', 'avata.png', 1, '0987654321', GETDATE(), 1);
END
GO

IF NOT EXISTS (SELECT 1 FROM dbo.users WHERE username = 'manager1')
BEGIN
    INSERT INTO dbo.users (email, username, fullname, password, avatar, roleid, phone, createddate, status)
    VALUES ('manager1@gmail.com', 'manager1', N'Nguyễn Văn Quản Lý', '$2a$10$7obh3bejiXzussxa.8ud2O5SAh.qf4oa1U/DXb49QAJS9XIG3pGq2', NULL, 2, '0901111111', GETDATE(), 1);
END
GO

IF NOT EXISTS (SELECT 1 FROM dbo.users WHERE username = 'user1')
BEGIN
    INSERT INTO dbo.users (email, username, fullname, password, avatar, roleid, phone, createddate, status)
    VALUES ('user1@gmail.com', 'user1', N'Trần Thị An', '$2a$10$7obh3bejiXzussxa.8ud2O5SAh.qf4oa1U/DXb49QAJS9XIG3pGq2', NULL, 5, '0902222222', GETDATE(), 1);
END
GO

IF NOT EXISTS (SELECT 1 FROM dbo.users WHERE username = 'user2')
BEGIN
    INSERT INTO dbo.users (email, username, fullname, password, avatar, roleid, phone, createddate, status)
    VALUES ('user2@gmail.com', 'user2', N'Lê Minh Bình', '$2a$10$7obh3bejiXzussxa.8ud2O5SAh.qf4oa1U/DXb49QAJS9XIG3pGq2', NULL, 5, '0903333333', GETDATE(), 1);
END
GO

IF NOT EXISTS (SELECT 1 FROM dbo.users WHERE username = 'user3')
BEGIN
    INSERT INTO dbo.users (email, username, fullname, password, avatar, roleid, phone, createddate, status)
    VALUES ('user3@gmail.com', 'user3', N'Phạm Thu Cúc', '$2a$10$7obh3bejiXzussxa.8ud2O5SAh.qf4oa1U/DXb49QAJS9XIG3pGq2', NULL, 5, '0904444444', GETDATE(), 0);
END
GO

IF OBJECT_ID('dbo.categories', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.categories (
        CategoryId INT IDENTITY(1,1) PRIMARY KEY,
        CategoryName NVARCHAR(100) NOT NULL,
        Images NVARCHAR(500) NULL,
        status INT NOT NULL DEFAULT 1
    );
END
GO

IF NOT EXISTS (SELECT 1 FROM dbo.categories)
BEGIN
    INSERT INTO dbo.categories (CategoryName, Images, status) VALUES
    (N'Điện thoại', 'https://placehold.co/200x120/4e73df/ffffff?text=Dien+Thoai', 1),
    (N'Laptop', 'https://placehold.co/200x120/1cc88a/ffffff?text=Laptop', 1),
    (N'Máy tính bảng', 'https://placehold.co/200x120/36b9cc/ffffff?text=Tablet', 1),
    (N'Tai nghe', 'https://placehold.co/200x120/f6c23e/ffffff?text=Tai+Nghe', 1),
    (N'Đồng hồ thông minh', 'https://placehold.co/200x120/e74a3b/ffffff?text=Smartwatch', 1),
    (N'Phụ kiện', 'https://placehold.co/200x120/858796/ffffff?text=Phu+Kien', 1),
    (N'Màn hình', 'https://placehold.co/200x120/5a5c69/ffffff?text=Man+Hinh', 1),
    (N'Bàn phím cơ', 'https://placehold.co/200x120/2e59d9/ffffff?text=Ban+Phim', 1),
    (N'Chuột không dây', 'https://placehold.co/200x120/17a673/ffffff?text=Chuot', 0);
END
GO
