package vn.edu.lucngan.repository;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import vn.edu.lucngan.dto.TourLockState;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TourLockRepositoryTest {

    @SuppressWarnings("unchecked")
    private static ObjectProvider<JdbcTemplate> providerOf(JdbcTemplate jdbc) {
        ObjectProvider<JdbcTemplate> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(jdbc);
        when(provider.getObject()).thenReturn(jdbc);
        return provider;
    }

    @Test
    @SuppressWarnings("unchecked")
    void tourLockQueriesUseActualSchemaColumnsInSqlServer() throws Exception {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        when(jdbc.queryForObject(anyString(), eq(Boolean.class))).thenReturn(Boolean.TRUE);

        ResultSet rs = mock(ResultSet.class);
        LocalDateTime lockedAt = LocalDateTime.of(2026, 12, 1, 10, 0);
        when(rs.getInt("tour_id")).thenReturn(2);
        when(rs.getString("slug")).thenReturn("mot-ngay-qua-ho-va-lang-nghe");
        when(rs.getNString("title")).thenReturn("Một ngày qua hồ và làng nghề");
        when(rs.getBoolean("booking_locked")).thenReturn(true);
        when(rs.getNString("lock_reason")).thenReturn("Bảo trì bến thuyền");
        when(rs.getTimestamp("locked_at")).thenReturn(Timestamp.valueOf(lockedAt));

        when(jdbc.query(anyString(), any(RowMapper.class), eq(2))).thenAnswer(inv -> {
            RowMapper<TourLockState.TourLock> mapper = inv.getArgument(1);
            return List.of(mapper.mapRow(rs, 0));
        });
        when(jdbc.query(anyString(), any(RowMapper.class))).thenAnswer(inv -> {
            RowMapper<TourLockState.TourLock> mapper = inv.getArgument(1);
            return List.of(mapper.mapRow(rs, 0));
        });
        when(jdbc.update(anyString(), any(), any(), any(), any(), any(), any())).thenReturn(1);

        var repo = new TourLockRepository(providerOf(jdbc));
        assertThat(repo.tourLockColumnsAvailable()).isTrue();

        Optional<TourLockState.TourLock> single = repo.findTourLock(2);
        assertThat(single).isPresent();
        assertThat(single.get().reason()).isEqualTo("Bảo trì bến thuyền");
        assertThat(single.get().lockedAt()).isEqualTo(lockedAt);

        List<TourLockState.TourLock> all = repo.listAllTourLocks();
        assertThat(all).hasSize(1);
        assertThat(all.get(0).slug()).isEqualTo("mot-ngay-qua-ho-va-lang-nghe");

        int updated = repo.updateTourLock(2, true, "Bảo trì bến thuyền", 1L);
        assertThat(updated).isEqualTo(1);

        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        verify(jdbc).query(sqlCaptor.capture(), any(RowMapper.class), eq(2));
        assertThat(sqlCaptor.getValue())
                .contains("lock_reason", "locked_at")
                .doesNotContain("booking_lock_reason", "booking_locked_at");

        ArgumentCaptor<String> listSqlCaptor = ArgumentCaptor.forClass(String.class);
        verify(jdbc).query(listSqlCaptor.capture(), any(RowMapper.class));
        assertThat(listSqlCaptor.getValue())
                .contains("lock_reason", "locked_at", "ORDER BY tour_id")
                .doesNotContain("booking_lock_reason", "booking_locked_at", "sort_order");

        ArgumentCaptor<String> updateSqlCaptor = ArgumentCaptor.forClass(String.class);
        verify(jdbc).update(updateSqlCaptor.capture(), any(), any(), any(), any(), any(), any());
        assertThat(updateSqlCaptor.getValue())
                .contains("lock_reason", "locked_until", "locked_at", "locked_by")
                .doesNotContain("booking_lock_reason", "booking_locked_until", "booking_locked_at", "booking_locked_by");
    }
}
