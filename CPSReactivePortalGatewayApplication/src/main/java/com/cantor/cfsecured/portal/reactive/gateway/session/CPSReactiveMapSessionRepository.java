package com.cantor.cfsecured.portal.reactive.gateway.session;

////////////////////////////////////////////////////////
//Class is completely commented out...
//Replaced by Spring Reactive Redis Session.
//Keeping temporarily until proven not needed.
//////////////////////////////////////////////////////


///**
// * A {@link ReactiveSessionRepository} backed by a {@link Map} and that uses a
// * {@link MapSession}. The injected {@link java.util.Map} can be backed by a distributed
// * NoSQL store like Hazelcast, for instance. Note that the supplied map must be a
// * non-blocking map, and is itself responsible for purging the expired sessions.
// *
// * <p>
// * The implementation does NOT support firing {@link SessionDeletedEvent} or
// * {@link SessionExpiredEvent}.
// * </p>
// *
// * @author Rob Winch
// * @since 2.0
// */
//@Slf4j
public class CPSReactiveMapSessionRepository {// implements ReactiveSessionRepository<CPSMapSession> {
//
//	/**
//	 * If non-null, this value is used to override
//	 * {@link Session#setMaxInactiveInterval(Duration)}.
//	 */
//	private Integer defaultMaxInactiveInterval;
//
//	private final IndexedCollection<CPSMapSession> sessions;
//
//	/**
//	 * Creates a new instance backed by the provided {@link Map}. This allows injecting a
//	 * distributed {@link Map}.
//	 *
//	 * @param sessions the {@link Map} to use. Cannot be null.
//	 */
//	public CPSReactiveMapSessionRepository(IndexedCollection<CPSMapSession> sessions) {
//		if (sessions == null) {
//			throw new IllegalArgumentException("sessions cannot be null");
//		}
//		this.sessions = sessions;
//	}
//
//	/**
//	 * If non-null, this value is used to override
//	 * {@link Session#setMaxInactiveInterval(Duration)}.
//	 * @param defaultMaxInactiveInterval the number of seconds that the {@link Session}
//	 * should be kept alive between client requests.
//	 */
//	public void setDefaultMaxInactiveInterval(int defaultMaxInactiveInterval) {
//		this.defaultMaxInactiveInterval = defaultMaxInactiveInterval;
//	}
//
//	@Override
//	public Mono<Void> save(CPSMapSession session) {
//		log.error("SAVE SESSION1 {}",session.getId());
//		return Mono.fromRunnable(() -> {
//			if (!session.getId().equals(session.getOriginalId())) {
//				CPSMapSession s1 = new CPSMapSession(session);
//				CPSMapSession s2 = new CPSMapSession(session);
//				s2.setId(session.getOriginalId());
//				boolean success = this.sessions.update(Collections.singleton(s1),Collections.EMPTY_SET);
//				log.error("REMOVING {}, {}",success,s1);
//				success = this.sessions.update(Collections.singleton(s2),Collections.EMPTY_SET);
//				log.error("REMOVING {}, {}",success,s2);
//
//				session.setOriginalId(session.getId());
//			}
//			CPSMapSession sess = new CPSMapSession(session);
//			log.error("SAVE SESSION {}",sess.getId());
//			this.sessions.add(sess);
//		});
//	}
//
//	@Override
//	public Mono<CPSMapSession> findById(String id) {
//		log.error("FIND SESSION1 {}",id);
//		// @formatter:off
//		return Mono.fromCallable(() -> { 
//			log.error("FIND SESSION {}",id);
//			Query<CPSMapSession> cq = equal(CPSMapSession.Session_ID, id);
//			ResultSet<CPSMapSession> sessR = this.sessions.retrieve(cq);
//			CPSMapSession x = null;
//			if( sessR.isNotEmpty() ) {
//				x = sessR.iterator().next();
//				log.error("FOUND {}",x);
//
//			}
//			if( x != null && !x.isExpired() ) {
//				return x;
//			}
//			return null;
//			/*
//			return	Mono.justOrEmpty(x)
//				.filter((session) -> !session.isExpired())
//				.map( CPSMapSession::new )
//				.switchIfEmpty(
//						deleteById(id).then(Mono.empty())
//				);*/
//		});
//		// @formatter:on
//	}
//
//	@Override
//	public Mono<Void> deleteById(String id) {
//		///////////FIX THIS
//		log.error("DELETE SESSION BY ID {}",id);
//		log.error("Searching by SESSION BY ID {}",id);
//		Query<CPSMapSession> cq = equal(CPSMapSession.Session_ID, id);
//		ResultSet<CPSMapSession> sessR = this.sessions.retrieve(cq);
//		log.error("Done searching by SESSION BY ID {}",id);
//		sessR.forEach(s -> { log.error("Deleting {}",s); this.sessions.remove(s); });
//		log.error("Done deleting by SESSION BY ID {}",id);
//		return Mono.empty();
//	}
//
//	@Override
//	public Mono<CPSMapSession> createSession() {
//		return Mono.defer(() -> {
//			CPSMapSession result = new CPSMapSession();
//			if (this.defaultMaxInactiveInterval != null) {
//				result.setMaxInactiveInterval(
//						Duration.ofSeconds(this.defaultMaxInactiveInterval));
//			}
//			return Mono.just(result);
//		});
//	}
//
}
