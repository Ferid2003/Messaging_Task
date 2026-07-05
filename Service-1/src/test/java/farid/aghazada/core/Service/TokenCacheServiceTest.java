package farid.aghazada.core.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

@ExtendWith(MockitoExtension.class)
class TokenCacheServiceTest {

    @Mock
    private CacheManager cacheManager;

    @Mock
    private Cache cache;

    @InjectMocks
    private TokenCacheService tokenCacheService;

    // ─── addToken ─────────────────────────────────────────────────────────────────

    @Test
    void addTokenPutsTokenInCache() {
        when(cacheManager.getCache("activeJwts")).thenReturn(cache);

        tokenCacheService.addToken("my.jwt.token");

        verify(cache).put("my.jwt.token", true);
    }

    @Test
    void addTokenDoesNothingWhenCacheIsNull() {
        when(cacheManager.getCache("activeJwts")).thenReturn(null);

        tokenCacheService.addToken("my.jwt.token");

        verify(cache, never()).put(any(), any());
    }

    // ─── removeToken ──────────────────────────────────────────────────────────────

    @Test
    void removeTokenEvictsTokenFromCache() {
        when(cacheManager.getCache("activeJwts")).thenReturn(cache);

        tokenCacheService.removeToken("my.jwt.token");

        verify(cache).evict("my.jwt.token");
    }

    @Test
    void removeTokenDoesNothingWhenCacheIsNull() {
        when(cacheManager.getCache("activeJwts")).thenReturn(null);

        tokenCacheService.removeToken("my.jwt.token");

        verify(cache, never()).evict(any());
    }

    // ─── isTokenActive ────────────────────────────────────────────────────────────

    @Test
    void isTokenActiveReturnsTrueWhenTokenExists() {
        when(cacheManager.getCache("activeJwts")).thenReturn(cache);
        when(cache.get("my.jwt.token")).thenReturn(() -> true);

        assertThat(tokenCacheService.isTokenActive("my.jwt.token")).isTrue();
    }

    @Test
    void isTokenActiveReturnsFalseWhenTokenNotInCache() {
        when(cacheManager.getCache("activeJwts")).thenReturn(cache);
        when(cache.get("my.jwt.token")).thenReturn(null);

        assertThat(tokenCacheService.isTokenActive("my.jwt.token")).isFalse();
    }

    @Test
    void isTokenActiveReturnsFalseWhenCacheIsNull() {
        when(cacheManager.getCache("activeJwts")).thenReturn(null);

        assertThat(tokenCacheService.isTokenActive("my.jwt.token")).isFalse();
    }

    // ─── isCacheAvailable ─────────────────────────────────────────────────────────

    @Test
    void isCacheAvailableReturnsTrueWhenCacheExists() {
        when(cacheManager.getCache("activeJwts")).thenReturn(cache);

        assertThat(tokenCacheService.isCacheAvailable()).isTrue();
    }

    @Test
    void isCacheAvailableReturnsFalseWhenCacheIsNull() {
        when(cacheManager.getCache("activeJwts")).thenReturn(null);

        assertThat(tokenCacheService.isCacheAvailable()).isFalse();
    }
}
