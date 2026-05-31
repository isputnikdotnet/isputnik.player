package net.isputnik.laika.core.data.playback

import net.isputnik.laika.core.data.db.PlaybackStateDao
import net.isputnik.laika.core.data.db.toDomain
import net.isputnik.laika.core.data.db.toEntity
import net.isputnik.laika.core.domain.model.PlaybackState
import net.isputnik.laika.core.domain.repository.PlaybackStateRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaybackStateRepositoryImpl @Inject constructor(
    private val dao: PlaybackStateDao,
) : PlaybackStateRepository {

    override suspend fun getForBook(bookId: String): PlaybackState? =
        dao.getForBook(bookId)?.toDomain()

    override suspend fun save(state: PlaybackState) {
        dao.upsert(state.toEntity())
    }
}
