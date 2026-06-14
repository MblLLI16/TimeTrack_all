using System.Security.Cryptography;

namespace TimeTracker
{
    public class AccessTokenManager
    {
        private const string TOKEN_FILE = "token.dat";

        public void WriteAccessToken(string token)
        {
            // Простое шифрование токена перед сохранением
            byte[] tokenBytes = System.Text.Encoding.UTF8.GetBytes(token);
            byte[] encryptedToken = ProtectedData.Protect(tokenBytes, null, DataProtectionScope.CurrentUser);
            File.WriteAllBytes(TOKEN_FILE, encryptedToken);
        }

        public string? ReadAccessToken()
        {
            try
            {
                if (!File.Exists(TOKEN_FILE))
                    return null;

                byte[] encryptedToken = File.ReadAllBytes(TOKEN_FILE);
                byte[] tokenBytes = ProtectedData.Unprotect(encryptedToken, null, DataProtectionScope.CurrentUser);
                return System.Text.Encoding.UTF8.GetString(tokenBytes);
            }
            catch
            {
                return null;
            }
        }

        public bool HasValidToken()
        {
            return !string.IsNullOrEmpty(ReadAccessToken());
        }

        public void ClearToken()
        {
            if (File.Exists(TOKEN_FILE))
            {
                File.Delete(TOKEN_FILE);
            }
        }
    }
}
