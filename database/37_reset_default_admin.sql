USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
GO

/* Tạo mới hoặc đặt lại mật khẩu tài khoản Admin mặc định: admin@lucngan.vn / Admin123 */
IF EXISTS (SELECT 1 FROM dbo.Users WHERE email = 'admin@lucngan.vn')
BEGIN
    UPDATE dbo.Users
    SET password_hash = '$2a$10$3NNOR.lg3k2oOU0pw2p8PuZ7OWLEOG4vNqgfvmabe5BVynutiupQW',
        role = 'ADMIN',
        is_enabled = 1
    WHERE email = 'admin@lucngan.vn';

    IF COL_LENGTH(N'dbo.Users', N'auth_version') IS NOT NULL
       AND COL_LENGTH(N'dbo.Users', N'revision') IS NOT NULL
    BEGIN
        EXEC sys.sp_executesql N'
            UPDATE dbo.Users
            SET auth_version = auth_version + 1,
                revision = revision + 1
            WHERE email = ''admin@lucngan.vn'';';
    END;
END
ELSE
BEGIN
    INSERT INTO dbo.Users (email, display_name, password_hash, role, is_enabled)
    VALUES ('admin@lucngan.vn', N'Quản trị viên hệ thống', '$2a$10$3NNOR.lg3k2oOU0pw2p8PuZ7OWLEOG4vNqgfvmabe5BVynutiupQW', 'ADMIN', 1);
END;
GO
