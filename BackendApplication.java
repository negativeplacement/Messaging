package com.negativeplacement.backend;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.Keys;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GenerationType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Index;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.ServletException;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.validation.Valid;
import java.io.InputStream;
import java.io.IOException;
import java.io.Serializable;
import java.net.URI;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.Principal;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Date;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.annotation.web.socket.EnableWebSocketSecurity;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.header.writers.XXssProtectionHeaderWriter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.http.HttpStatusCode;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.model.ChecksumAlgorithm;
import software.amazon.awssdk.services.s3.model.ChecksumMode;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.CreateBucketResponse;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.services.s3.S3Client;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@EnableAsync
@EnableJpaRepositories(repositoryBaseClass = ModelRepository_.class)
@SpringBootApplication
public class BackendApplication{
	public static void main(String[] args){
		SpringApplication.run(BackendApplication.class, args);
	}
}

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(indexes = {@Index(columnList = "message_id, created DESC", name = "message_attachment_idx")}, name = "attachments")
class Attachment{
	@Column(name = "id", nullable = false, updatable = false)
	@GeneratedValue(strategy = GenerationType.UUID)
    @Id
    @NotNull
	private UUID id;
	@Column(name = "message_id", nullable = false, updatable = false)
	@NotNull
	private UUID message_id;
	@Column(name = "uri", nullable = false, unique = true, updatable = true)
	@NotBlank
	private String uri;
	@Column(name = "name", nullable = false, updatable = false)
	@NotBlank
	private String name;
	@Column(name = "mime_type", nullable = false, updatable = false)
	@NotBlank
	private String mime_type;
	@Column(name = "extension", nullable = false, updatable = false)
	@NotBlank
	private String extension;
	@Column(name = "size", nullable = false, updatable = false)
	@NotNull
	@Positive
	private Long size;
	@Column(name = "checksum", nullable = false, updatable = true)
    @NotBlank
    private String checksum;
	@Column(name = "created", nullable = false, updatable = false)
	@CreatedDate
	@NotNull
	private Instant created;
	@Column(name = "updated", nullable = false, updatable = true)
	@LastModifiedDate
	@NotNull
	private Instant updated;
	@Column(name = "deleted", nullable = true, updatable = true)
	private Instant deleted;

	Attachment(){}

	Attachment(
		UUID message_id,
		String uri,
		String name,
		String mime_type,
		String extension,
		Long size,
		String checksum,
		Instant deleted
	){
		this.message_id 	= message_id;
		this.uri 			= uri;
		this.name 			= name;
		this.mime_type 		= mime_type;
		this.extension 		= extension;
		this.size 			= size;
		this.checksum 		= checksum;
		this.deleted 		= deleted;
	}

	UUID id(){
		return this.id;
	}

	UUID message_id(){
		return this.message_id;
	}

	String uri(){
		return this.uri;
	}

	void uri(String uri){
		this.uri = uri;
	}

	String name(){
		return this.name;
	}

	String mime_type(){
		return this.mime_type;
	}

	String extension(){
		return this.extension;
	}

	Long size(){
		return this.size;
	}

	String checksum(){
		return this.checksum;
	}

	void checksum(String checksum){
		this.checksum = checksum;
	}

	Instant created(){
		return this.created;
	}

	Instant updated(){
		return this.updated;
	}

	Instant deleted(){
		return this.deleted;
	}

	void deleted(Instant deleted){
		this.deleted = deleted;
	}
}

record ReactionComposite(
	UUID message_id,
	UUID user_id
) implements Serializable{}

@Entity
@EntityListeners(AuditingEntityListener.class)
@IdClass(ReactionComposite.class)
@Table(name = "reactions")
class Reaction{
	@Column(name = "message_id", nullable = false, updatable = false)
	@Id
	@NotNull
	private UUID message_id;
	@Column(name = "user_id", nullable = false, updatable = false)
	@Id
	@NotNull
	private UUID user_id;
	@Column(name = "emoji", nullable = false, updatable = true)
	@NotBlank
	private String emoji;
	@Column(name = "created", nullable = false, updatable = false)
	@CreatedDate
	@NotNull
	private Instant created;
	@Column(name = "updated", nullable = false, updatable = true)
	@LastModifiedDate
	@NotNull
	private Instant updated;

	Reaction(){}

	Reaction(
		UUID message_id,
		UUID user_id,
		String emoji
	){
		this.message_id 	= message_id;
		this.user_id 		= user_id;
		this.emoji 			= emoji;
	}

	UUID message_id(){
		return this.message_id;
	}

	UUID user_id(){
		return this.user_id;
	}

	String emoji(){
		return this.emoji;
	}

	void emoji(String emoji){
		this.emoji = emoji;
	}

	Instant created(){
		return this.created;
	}

	Instant updated(){
		return this.updated;
	}
}

enum MessageType{
	Audio,
	Event,
	File,
	Image,
	Text,
	Video
}

enum MessageStatus{
	Delivered,
	Failed,
	Sent
}

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(indexes = {@Index(columnList = "client_id", name = "client_message_idx"), @Index(columnList = "conversation_id, created DESC", name = "conversation_message_idx")}, name = "messages")
class Message_{
	@Column(name = "id", nullable = false, updatable = false)
	@GeneratedValue(strategy = GenerationType.UUID)
    @Id
    @NotNull
	private UUID id;
	@Column(name = "type", nullable = false, updatable = false)
	@Enumerated(EnumType.STRING)
	@NotNull
	private MessageType type;
	@Column(name = "client_id", nullable = false, unique = true, updatable = false)
	@NotNull
	private UUID client_id;
	@Column(name = "conversation_id", nullable = false, updatable = false)
	@NotNull
	private UUID conversation_id;
	@Column(name = "user_id", nullable = true, updatable = false)
	private UUID user_id;
	@Column(name = "reply_id", nullable = true, updatable = false)
	private UUID reply_id;
	@Column(name = "content", nullable = true, updatable = true)
	private String content;
	@Column(name = "attachment", nullable = false, updatable = false)
	private Boolean attachment;
	@Column(name = "status", nullable = false, updatable = true)
	@Enumerated(EnumType.STRING)
	@NotNull
	private MessageStatus status;
	@Column(name = "created", nullable = false, updatable = false)
	@CreatedDate
	@NotNull
	private Instant created;
	@Column(name = "updated", nullable = false, updatable = true)
	@LastModifiedDate
	@NotNull
	private Instant updated;
	@Column(name = "deleted", nullable = true, updatable = true)
	private Instant deleted;

	Message_(){}

	Message_(
		MessageType type,
		UUID client_id,
		UUID conversation_id,
		UUID user_id,
		UUID reply_id,
		String content,
		Boolean attachment,
		MessageStatus status,
		Instant deleted
	){
		this.type 				= type;
		this.client_id 			= client_id;
		this.conversation_id 	= conversation_id;
		this.user_id 			= user_id;
		this.reply_id 			= reply_id;
		this.content 			= content;
		this.attachment 		= attachment;
		this.status 			= status;
		this.deleted 			= deleted;
	}

	UUID id(){
		return this.id;
	}

	MessageType type(){
		return this.type;
	}

	UUID client_id(){
		return this.client_id;
	}

	UUID conversation_id(){
		return this.conversation_id;
	}

	UUID user_id(){
		return this.user_id;
	}

	UUID reply_id(){
		return this.reply_id;
	}

	String content(){
		return this.content;
	}

	void content(String content){
		this.content = content;
	}

	Boolean attachment(){
		return this.attachment;
	}

	MessageStatus status(){
		return this.status;
	}

	void status(MessageStatus status){
		this.status = status;
	}

	Instant created(){
		return this.created;
	}

	Instant updated(){
		return this.updated;
	}

	Instant deleted(){
		return this.deleted;
	}

	void deleted(Instant deleted){
		this.deleted = deleted;
	}
}

enum ConversationRole{
	Admin,
	Member,
	Moderator
}

enum MemberStatus{
	Active,
	Declined,
	Exited,
	Pending,
	Removed
} // pending for invite / accept meessage

record MemberComposite(
	UUID conversation_id,
	UUID user_id
) implements Serializable{}

@Entity
@EntityListeners(AuditingEntityListener.class)
@IdClass(MemberComposite.class)
@Table(indexes = {@Index(columnList = "user_id, updated DESC", name = "user_conversations_idx")}, name = "members")
class Member{
	@Column(name = "conversation_id", nullable = false, updatable = false)
	@Id
	@NotNull
	private UUID conversation_id;
	@Column(name = "user_id", nullable = false, updatable = false)
	@Id
	@NotNull
	private UUID user_id;
	@Column(name = "role", nullable = false, updatable = true)
	@Enumerated(EnumType.STRING)
	@NotNull
	private ConversationRole role;
	@Column(name = "unread", nullable = false, updatable = true)
	private long unread;
	@Column(name = "archived", nullable = false, updatable = true)
	private boolean archived;
	@Column(name = "status", nullable = false, updatable = true)
	@Enumerated(EnumType.STRING)
	@NotNull
	private MemberStatus status;
	@Column(name = "created", nullable = false, updatable = false)
	@CreatedDate
	@NotNull
	private Instant created;
	@Column(name = "joined", nullable = true, updatable = true)
	private Instant joined;
	@Column(name = "exited", nullable = true, updatable = true)
	private Instant departed;
	@Column(name = "updated", nullable = false, updatable = true)
	@LastModifiedDate
	@NotNull
	private Instant updated;
	@Column(name = "deleted", nullable = true, updatable = true)
	private Instant deleted;

	Member(){}

	Member(
		UUID conversation_id,
		UUID user_id,
		ConversationRole role,
		long unread,
		boolean archived,
		MemberStatus status,
		Instant joined,
		Instant departed,
		Instant deleted
	){
		this.conversation_id 	= conversation_id;
		this.user_id 			= user_id;
		this.role 				= role;
		this.unread 			= unread;
		this.archived 			= archived;
		this.status 			= status;
		this.joined 			= joined;
		this.departed 			= departed;
		this.deleted 			= deleted;
	}

	UUID conversation_id(){
		return this.conversation_id;
	}

	UUID user_id(){
		return this.user_id;
	}

	ConversationRole role(){
		return this.role;
	}

	void role(ConversationRole role){
		this.role = role;
	}

	long unread(){
		return this.unread;
	}

	void unread(long unread){
		this.unread = unread;
	}

	boolean archived(){
		return this.archived;
	}

	void archived(boolean archived){
		this.archived = archived;
	}

	MemberStatus status(){
		return this.status;
	}

	void status(MemberStatus status){
		this.status = status;
	}

	Instant created(){
		return this.created;
	}

	Instant joined(){
		return this.joined;
	}

	void joined(Instant joined){
		this.joined = joined;
	}

	Instant departed(){
		return this.departed;
	}

	void departed(Instant departed){
		this.departed = departed;
	}

	Instant updated(){
		return this.updated;
	}

	Instant deleted(){
		return this.deleted;
	}

	void deleted(Instant deleted){
		this.deleted = deleted;
	}
}

enum ConversationType{
	Group,
	Private
}

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "conversations")
class Conversation{
	@Column(name = "id", nullable = false, updatable = false)
    @GeneratedValue(strategy = GenerationType.UUID)
    @Id
    @NotNull
	private UUID id;
	@Column(name = "type", nullable = false, updatable = false)
	@Enumerated(EnumType.STRING)
	@NotNull
	private ConversationType type;
	@Column(name = "profile", nullable = false, updatable = true)
	@NotBlank
	private String profile;
	@Column(name = "name", nullable = false, updatable = true)
	@NotBlank
	private String name;
	@Column(name = "dispatch", nullable = true, updatable = true)
	private UUID dispatch;
	@Column(name = "dispatched", nullable = true, updatable = true)
	private Instant dispatched;
	@Column(name = "created", nullable = false, updatable = false)
	@CreatedDate
	@NotNull
	private Instant created;
	@Column(name = "updated", nullable = false, updatable = true)
	@LastModifiedDate
	@NotNull
	private Instant updated;
	@Column(name = "deleted", nullable = true, updatable = true)
	private Instant deleted;

	Conversation(){}

	Conversation(
		ConversationType type,
		String profile,
		String name,
		UUID dispatch,
		Instant dispatched,
		Instant deleted
	){
		this.type 			= type;
		this.profile 		= profile;
		this.name 			= name;
		this.dispatch 		= dispatch;
		this.dispatched 	= dispatched;
		this.deleted 		= deleted;
	}

	UUID id(){
		return this.id;
	}

	ConversationType type(){
		return this.type;
	}

	String profile(){
		return this.profile;
	}

	void profile(String profile){
		this.profile = profile;
	}

	String name(){
		return this.name;
	}

	void name(String name){
		this.name = name;
	}

	UUID dispatch(){
		return this.dispatch;
	}

	void dispatch(UUID dispatch){
		this.dispatch = dispatch;
	}

	Instant dispatched(){
		return this.dispatched;
	}

	void dispatched(Instant dispatched){
		this.dispatched = dispatched;
	}

	Instant created(){
		return this.created;
	}

	Instant updated(){
		return this.updated;
	}

	Instant deleted(){
		return this.deleted;
	}

	void deleted(Instant deleted){
		this.deleted = deleted;
	}
}

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "users")
class User{
	@Column(name = "id", nullable = false, updatable = false)
    @GeneratedValue(strategy = GenerationType.UUID)
    @Id
    @NotNull
	private UUID id;
	@Column(name = "profile", nullable = false, updatable = true)
	@NotBlank
	private String profile;
	@Column(name = "display_name", nullable = false, updatable = true)
	@NotBlank
	private String display_name;
	@Column(name = "username", nullable = false, updatable = true)
	@NotBlank
	private String username;
	@Column(name = "biography", nullable = true, updatable = true)
	private String biography;
	@Column(name = "email", nullable = false, unique = true, updatable = true)
	@Email
	@NotBlank
	private String email;
	@Column(name = "password", nullable = false, updatable = true)
	@NotBlank
	private String password;
	@Column(name = "created", nullable = false, updatable = false)
	@CreatedDate
	@NotNull
	private Instant created;
	@Column(name = "updated", nullable = false, updatable = true)
	@LastModifiedDate
	@NotNull
	private Instant updated;
	@Column(name = "deleted", nullable = true, updatable = true)
	private Instant deleted;

	User(){}

	User(
		String profile,
		String display_name,
		String username,
		String biography,
		String email,
		String password,
		Instant deleted
	){
		this.profile 		= profile;
		this.display_name 	= display_name;
		this.username 		= username;
		this.biography 		= biography;
		this.email 			= email;
		this.password 		= password;
		this.deleted 		= deleted;
	}

	UUID id(){
		return this.id;
	}

	String profile(){
		return this.profile;
	}

	void profile(String profile){
		this.profile = profile;
	}

	String display_name(){
		return this.display_name;
	}

	void display_name(String display_name){
		this.display_name = display_name;
	}

	String username(){
		return this.username;
	}

	void username(String username){
		this.username = username;
	}

	String biography(){
		return this.biography;
	}

	void biography(String biography){
		this.biography = biography;
	}

	String email(){
		return this.email;
	}

	void email(String email){
		this.email = email;
	}

	String password(){
		return this.password;
	}

	void password(String password){
		this.password = password;
	}

	Instant created(){
		return this.created;
	}

	Instant updated(){
		return this.updated;
	}

	Instant deleted(){
		return this.deleted;
	}

	void deleted(Instant deleted){
		this.deleted = deleted;
	}
}

enum Privacy{
	Contacts,
	Everyone,
	Exception,
	Nobody
}

enum DisappearingMessage{
	Day,
	Month,
	Off,
	Week
}

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "settings")
class Setting{
	@Column(name = "user_id", nullable = false, updatable = false)
	@Id
	@NotNull
	private UUID user_id;
	@Column(name = "group_notification", nullable = false, updatable = true)
	private boolean group_notification;
	@Column(name = "message_notification", nullable = false, updatable = true)
	private boolean message_notification;
	@Column(name = "reaction_notification", nullable = false, updatable = true)
	private boolean reaction_notification;
	@Column(name = "presense", nullable = false, updatable = true)
	@Enumerated(EnumType.STRING)
	@NotNull
	private Privacy presense; // to see if youre currently online & last seen
	@Column(name = "profile", nullable = false, updatable = true)
	@Enumerated(EnumType.STRING)
	@NotNull
	private Privacy profile;
	@Column(name = "biography", nullable = false, updatable = true)
	@Enumerated(EnumType.STRING)
	@NotNull
	private Privacy biography;
	@Column(name = "conversation_group", nullable = false, updatable = true)
	@Enumerated(EnumType.STRING)
	@NotNull
	private Privacy conversation_group;
	@Column(name = "disappearing_message", nullable = false, updatable = true)
	@Enumerated(EnumType.STRING)
	@NotNull
	private DisappearingMessage disappearing_message;
	@Column(name = "read_receipt", nullable = false, updatable = true)
	private boolean read_receipt;
	@Column(name = "updated", nullable = false, updatable = true)
	@LastModifiedDate
	@NotNull
	private Instant updated;

	Setting(){}

	Setting(
		UUID user_id,
		boolean group_notification,
		boolean message_notification,
		boolean reaction_notification,
		Privacy presense,
		Privacy profile,
		Privacy biography,
		Privacy conversation_group,
		DisappearingMessage disappearing_message,
		boolean read_receipt
	){
		this.user_id = user_id;
		this.group_notification 	= group_notification;
		this.message_notification 	= message_notification;
		this.reaction_notification 	= reaction_notification;
		this.presense 				= presense;
		this.profile 				= profile;
		this.biography 				= biography;
		this.conversation_group 	= conversation_group;
		this.disappearing_message 	= disappearing_message;
		this.read_receipt 			= read_receipt;
	}

	UUID user_id(){return this.user_id;}

	boolean group_notification(){return this.group_notification;}

	void group_notification(boolean group_notification){this.group_notification = group_notification;}

	boolean message_notification(){return this.message_notification;}

	void message_notification(boolean message_notification){this.message_notification = message_notification;}

	boolean reaction_notification(){return this.reaction_notification;}

	void reaction_notification(boolean reaction_notification){this.reaction_notification = reaction_notification;}

	Privacy presense(){return this.presense;}

	void presense(Privacy presense){this.presense = presense;}

	Privacy profile(){return this.profile;}

	void profile(Privacy profile){this.profile = profile;}

	Privacy biography(){return this.biography;}

	void biography(Privacy biography){this.biography = biography;}

	Privacy conversation_group(){return this.conversation_group;}

	void conversation_group(Privacy conversation_group){this.conversation_group = conversation_group;}

	DisappearingMessage disappearing_message(){return this.disappearing_message;}

	void disappearing_message(DisappearingMessage disappearing_message){this.disappearing_message = disappearing_message;}

	boolean read_receipt(){return this.read_receipt;}

	void read_receipt(boolean read_receipt){this.read_receipt = read_receipt;}

	Instant updated(){return this.updated;}
} // Blocked Contacts: A dedicated blocklist to manage and unblock users.

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "sessions")
class Session{
	@Column(name = "id", nullable = false, updatable = false)
    @GeneratedValue(strategy = GenerationType.UUID)
    @Id
    @NotNull
	private UUID id;
	@Column(name = "user_id", nullable = false, updatable = false)
	@NotNull
	private UUID user_id;
	@Column(name = "ip_address", nullable = false, updatable = false)
	@NotBlank
	private String ip_address;
	@Column(name = "browser", nullable = false, updatable = false)
	@NotBlank
	private String browser;
	@Column(name = "browser_version", nullable = false, updatable = false)
	@NotBlank
	private String browser_version;
	@Column(name = "operating_system", nullable = false, updatable = false)
	@NotBlank
	private String operating_system;
	@Column(name = "architecture", nullable = false, updatable = false)
	@NotBlank
	private String architecture;
	@Column(name = "platform", nullable = false, updatable = false)
	@NotBlank
	private String platform;
	@Column(name = "platform_details", nullable = false, updatable = false)
	@NotBlank
	private String platform_details;
	@Column(name = "revoked", nullable = false, updatable = true)
	private boolean revoked; // use to log out of all devices
	@Column(name = "expires", nullable = false, updatable = false)
	@NotNull
	private Instant expires; // set to like 7 days from creation, cannot be renewed new one needs to be issued (reject the refresh when deadline is reached and redirect for a new login session, so basically just sign them out)
	@Column(name = "created", nullable = false, updatable = false)
	@CreatedDate
	@NotNull
	private Instant created;
	@Column(name = "updated", nullable = false, updatable = true)
	@LastModifiedDate
	@NotNull
	private Instant updated;

	Session(){}

	Session(
		UUID user_id,
		String ip_address,
		String browser,
		String browser_version,
		String operating_system,
		String architecture,
		String platform,
		String platform_details,
		boolean revoked,
		Instant expires
	){
		this.user_id 			= user_id;
		this.ip_address 		= ip_address;
		this.browser 			= browser;
		this.browser_version 	= browser_version;
		this.operating_system 	= operating_system;
		this.architecture 		= architecture;
		this.platform 			= platform;
		this.platform_details 	= platform_details;
		this.revoked 			= revoked;
		this.expires 			= expires;
	}

	UUID id(){return this.id;}

	UUID user_id(){return this.user_id;}

	String ip_address(){return this.ip_address;}

	String browser(){return this.browser;}

	String browser_version(){return this.browser_version;}

	String operating_system(){return this.operating_system;}

	String architecture(){return this.architecture;}

	String platform(){return this.platform;}

	String platform_details(){return this.platform_details;}

	boolean revoked(){return this.revoked;}

	void revoked(boolean revoked){this.revoked = revoked;}

	Instant expires(){return this.expires;}

	Instant created(){return this.created;}

	Instant updated(){return this.updated;}
}

@Configuration
@EnableCaching
class CachingConfiguration{
	@Bean
	CacheManager cache_manager(RedisConnectionFactory redis_connection_factory){
		RedisCacheConfiguration cache_configuration = RedisCacheConfiguration.defaultCacheConfig().entryTtl(Duration.ofHours(1)).disableCachingNullValues().serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
		.serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(GenericJacksonJsonRedisSerializer.builder().build()));
        Map<String, RedisCacheConfiguration> initial_cache_configurations = new HashMap<>();
        List<String> actors = List.of("Media", "Comment", "Post", "User");
        actors.forEach(actor -> initial_cache_configurations.put(actor, cache_configuration));
		return RedisCacheManager.builder(redis_connection_factory).cacheDefaults(cache_configuration).withInitialCacheConfigurations(initial_cache_configurations).disableCreateOnMissingCache().build();
	}

	@Bean
	RedisTemplate<String, Object> redis_template(RedisConnectionFactory redis_connection_factory){
		RedisTemplate<String, Object> template = new RedisTemplate<>();
		template.setConnectionFactory(redis_connection_factory);
		template.setKeySerializer(new StringRedisSerializer());
		template.setValueSerializer(GenericJacksonJsonRedisSerializer.builder().build());
		template.setHashKeySerializer(new StringRedisSerializer());
		template.setHashValueSerializer(GenericJacksonJsonRedisSerializer.builder().build());
		return template;
	}
}

@NoRepositoryBean
interface ModelRepository<T> extends JpaRepository<T, UUID>{
    Class<T> entity_class();
    
    EntityManager entity_manager();

    /*@NativeQuery(value = "SELECT EXISTS (SELECT 1 FROM pg_tables WHERE tablename = LOWER(:table_name)")
    boolean table(@Param("table_name") String table_name);*/
}

class ModelRepository_<T> extends SimpleJpaRepository<T, UUID> implements ModelRepository<T>{
    private final Class<T> entity_class;
    private final EntityManager entity_manager;

    ModelRepository_(JpaEntityInformation<T, ?> entity_information, EntityManager entity_manager){
        super(entity_information, entity_manager);
        this.entity_class       = entity_information.getJavaType();
        this.entity_manager     = entity_manager;
    }
    
    @Override
    public Class<T> entity_class(){return this.entity_class;}
    
    @Override
    public EntityManager entity_manager(){return this.entity_manager;}
}

record AttachmentRequest(
	UUID id,
	String uri,
	String name,
	String mime_type,
	String extension,
	long size,
	String checksum,
	Instant created
){}

record MessageAttachment(
	String uri,
	String name,
	String mime_type,
	String extension,
	long size,
	String checksum
){}

@Repository
interface AttachmentRepository extends ModelRepository<Attachment>{
	@Modifying
	@NativeQuery(value = """
		WITH files AS (SELECT * FROM json_to_recordset(CAST(:message_attachments AS json)) WITH ORDINALITY AS file(uri TEXT, name TEXT, mime_type TEXT, extension TEXT, size BIGINT, checksum TEXT, ordinality BIGINT)), 
		attachment AS (INSERT INTO attachments (message_id, uri, name, mime_type, extension, size, checksum) SELECT NULL, files.uri, files.name, files.mime_type, files.extension, files.size, files.checksum FROM files ORDER BY files.ordinality ASC RETURNING id) 
		SELECT ARRAY(SELECT id FROM attachment) AS result
	""")
	List<UUID> attachment(List<MessageAttachment> message_attachments);

	@Modifying
	@NativeQuery(value = "UPDATE attachments SET uri = :uri, updated = NOW() WHERE id = :id")
	int uri(@Param("id") UUID id, @Param("uri") String uri);

	@Modifying
	@NativeQuery(value = "UPDATE attachments SET checksum = :checksum, updated = NOW() WHERE id = :id")
	int checksum(@Param("id") UUID id, @Param("checksum") String checksum);
	
	@Modifying
	@NativeQuery(value = "UPDATE attachments SET updated = NOW(), deleted = NOW() WHERE id = :id")
	int deleted(@Param("id") UUID id);
	
	@Modifying
	@NativeQuery(value = "DELETE FROM attachments WHERE id = :id")
    int delete(@Param("id") UUID id);

	@NativeQuery(value = "SELECT attachments.id, attachments.uri, attachments.name, attachments.mime_type, attachments.extension, attachments.size, attachments.checksum, attachments.created FROM attachments INNER JOIN messages ON attachments.message_id = messages.id WHERE messages.conversation_id = :conversation_id AND messages.attachment AND messages.deleted IS NULL ORDER BY attachment.created, attachment.id DESC")
	Slice<AttachmentRequest> conversation_attachments(@Param("conversation_id") UUID conversation_id, Pageable pageable);
}

record ReactionRequest(
	UUID user_id,
	String emoji,
	Instant updated
){}

@Repository
interface ReactionRepository extends ModelRepository<Reaction>{
	@NativeQuery(value = "INSERT INTO reactions (message_id, user_id, emoji) VALUES (:message_id, :user_id, :emoji)")
	int reaction(@Param("message_id") UUID message_id, @Param("user_id") UUID user_id, @Param("emoji") String emoji);

	@Modifying
	@NativeQuery(value = "UPDATE reactions SET emoji = :emoji, updated = NOW() WHERE message_id = :message_id AND user_id = :user_id")
	int emoji(@Param("message_id") UUID message_id, @Param("user_id") UUID user_id, @Param("emoji") String emoji);

	@Modifying
	@NativeQuery(value = "DELETE FROM reactions WHERE message_id = :message_id AND user_id = :user_id")
    int delete(@Param("message_id") UUID message_id, @Param("user_id") UUID user_id);

	@NativeQuery(value = "SELECT reactions.user_id, reactions.emoji, reactions.updated FROM reactions INNER JOIN messages ON reactions.message_id = messages.id AND messages.deleted IS NULL WHERE reactions.message_id = :message_id ORDER BY reactions.updated DESC")
	Slice<ReactionRequest> message_reactions(@Param("message_id") UUID message_id, Pageable pageable);
}

record MessageRequest(
	UUID id,
	UUID client_id,
	UUID user_id,
	UUID reply_id,
	MessageType type,
	String content,
	List<AttachmentRequest> attachments,
	MessageStatus status,
	Instant created,
	Instant updated
){}

record MessageResponse(
	UUID id,
	Instant created
){}

@Repository
interface MessageRepository extends ModelRepository<Message_>{
	@NativeQuery(value = "INSERT INTO messages (type, client_id, conversation_id, user_id, reply_id, content, status) VALUES (:type, :client_id, :conversation_id, :user_id, :reply_id, :content, :status) RETURNING id, created")
	Optional<MessageResponse> message(@Param("type") MessageType type, @Param("client_id") UUID client_id, @Param("conversation_id") UUID conversation_id, @Param("user_id") UUID user_id, @Param("reply_id") UUID reply_id, @Param("content") String content, @Param("status") MessageStatus status);

	@NativeQuery(value = """
		WITH message AS (INSERT INTO messages (type, client_id, conversation_id, user_id, reply_id, content, attachment, status) VALUES (:type, :client_id, :conversation_id, :user_id, :reply_id, :content, TRUE, :status) RETURNING id, conversation_id, created), 
		conversation_dispatch AS (UPDATE conversations SET dispatch = message.id, dispatched = message.created FROM message WHERE conversations.id = message.conversation_id), 
		attachment AS (UPDATE attachments SET message_id = :message.id FROM message WHERE attachments.id ANY(CAST(:message_attachments AS UUID[])))
		SELECT id, created FROM message
	""")
	Optional<MessageResponse> message(@Param("type") MessageType type, @Param("client_id") UUID client_id, @Param("conversation_id") UUID conversation_id, @Param("user_id") UUID user_id, @Param("reply_id") UUID reply_id, @Param("content") String content, @Param("attachments") UUID[] message_attachments, @Param("status") MessageStatus status);

	@Modifying
	@NativeQuery(value = "UPDATE messages SET content = :content, updated = NOW() WHERE id = :id AND user_id = :user_id AND created >= NOW() - INTERVAL '15 minutes'")
	int content(@Param("id") UUID id, @Param("content") String content, @Param("user_id") UUID user_id);

	@Modifying
	@NativeQuery(value = "UPDATE messages SET status = :status, updated = NOW() WHERE id = :id")
	int status(@Param("id") UUID id, @Param("status") MessageStatus status);

	@Modifying
	@NativeQuery(value = "UPDATE messages SET updated = NOW(), deleted = NOW() WHERE id = :id AND user_id = :user_id")
	int deleted(@Param("id") UUID id, @Param("user_id") UUID user_id);
	
	@Modifying
	@NativeQuery(value = "DELETE FROM messages WHERE id = :id")
    int delete(@Param("id") UUID id);
}

record ConversationMember(
	UUID user_id,
	ConversationRole role,
	MemberStatus status
){}

@Repository
interface MemberRepository extends ModelRepository<Member>{ //Use EventPlanner or whatever to fire updates to the ui
	@Modifying
	@NativeQuery(value = """
		WITH conversation_members AS (SELECT * FROM json_to_recordset(CAST(:conversation_members AS json)) WITH ORDINALITY AS file(user_id UUID, role ConversationRole, status MemberStatus, ordinality BIGINT)), 
		INSERT INTO members (conversation_id, user_id, role, status) SELECT :conversation_id, conversation_members.user_id, conversation_members.role, conversation_members.status FROM conversation_members ORDER BY conversation_members.ordinality ASC
	""")
	int member(@Param("conversation_id") UUID conversation_id, List<ConversationMember> conversation_members);

	@NativeQuery(value = "SELECT EXISTS (SELECT 1 FROM members WHERE conversation_id = :conversation_id AND user_id = :user_id)")
	boolean member(@Param("conversation_id") UUID conversation_id, @Param("user_id") UUID user_id);

	@Modifying
	@NativeQuery(value = "UPDATE members SET role = :role, updated = NOW() WHERE conversation_id = :conversation_id AND user_id = :user_id")
	int role(@Param("conversation_id") UUID conversation_id, @Param("user_id") UUID user_id, @Param("role") ConversationRole role);

	@Modifying
	@NativeQuery(value = "UPDATE members SET unread = :unread, updated = NOW() WHERE conversation_id = :conversation_id AND user_id = :user_id")
	int unread(@Param("conversation_id") UUID conversation_id, @Param("user_id") UUID user_id, @Param("unread") Long unread);

	@Modifying
	@NativeQuery(value = "UPDATE members SET status = :status, updated = NOW() WHERE conversation_id = :conversation_id AND user_id = :user_id")
	int status(@Param("conversation_id") UUID conversation_id, @Param("user_id") UUID user_id, @Param("status") MemberStatus status);

	@Modifying
	@NativeQuery(value = "UPDATE members SET status = :status, joined = NOW(), updated = NOW() WHERE conversation_id = :conversation_id AND user_id = :user_id")
	int joined(@Param("conversation_id") UUID conversation_id, @Param("user_id") UUID user_id, @Param("status") MemberStatus status);

	@Modifying
	@NativeQuery(value = "UPDATE members SET status = :status, updated = NOW(), departed = NOW() WHERE conversation_id = :conversation_id AND user_id = :user_id")
	int departed(@Param("conversation_id") UUID conversation_id, @Param("user_id") UUID user_id, @Param("status") MemberStatus status);

	@Modifying
	@NativeQuery(value = "UPDATE members SET status = :status, updated = NOW(), deleted = NOW() WHERE conversation_id = :conversation_id AND user_id = :user_id")
	int deleted(@Param("conversation_id") UUID conversation_id, @Param("user_id") UUID user_id, @Param("status") MemberStatus status);
	
	@Modifying
	@NativeQuery(value = "DELETE FROM members WHERE WHERE conversation_id = :conversation_id AND user_id = :user_id")
    int delete(@Param("conversation_id") UUID conversation_id, @Param("user_id") UUID user_id);
}

record MemberRequest(
	UUID user_id,
	String display_name,
	String username,
	ConversationRole role,
	Long unread
){}

record ConversationRequest(
	UUID id,
	ConversationType type,
	String profile,
	String name,
	List<MemberRequest> members,
	List<MessageRequest> messages,
	UUID dispatch,
	Instant dispatched,
	Long unread,
	Instant created,
	Instant updated
){}

record ConversationResponse(
	UUID conversation_id,
	UUID message_id,
	Instant created
){}

@Repository
interface ConversationRepository extends ModelRepository<Conversation>{
	@NativeQuery(value = """
		WITH conversation AS (INSERT INTO conversations (type, profile, name) VALUES (:conversation_type, :profile, :name) RETURNING id, created), 
		message AS (INSERT INTO messages (type, client_id, conversation_id, user_id, reply_id, content, attachment, status) SELECT :message_type, :client_id, conversation.id, :user_id, :reply_id, :content, :attachment, :status FROM conversation RETURNING id, conversation_id, created), 
		conversation_dispatch AS (UPDATE conversations SET dispatch = message.id, dispatched = message.created FROM message WHERE conversations.id = message.conversation_id), 
		attachment AS (UPDATE attachments SET message_id = :message.id FROM message WHERE attachments.id ANY(CAST(:message_attachments AS UUID[])))
		SELECT conversation.id AS conversation_id, message.id AS message_id, conversation.created FROM conversation JOIN message ON message.conversation_id = conversation.id
	""")
	Optional<ConversationResponse> conversation(@Param("conversation_type") ConversationType conversation_type, @Param("profile") String profile, @Param("name") String name, @Param("message_type") MessageType message_type, @Param("client_id") UUID client_id, @Param("user_id") UUID user_id, @Param("reply_id") UUID reply_id, @Param("content") String content, @Param("message_attachments") UUID[] message_attachments, @Param("status") MessageStatus status);

	@NativeQuery(value = "SELECT EXISTS (SELECT 1 FROM conversations WHERE id = :id AND type = :type)")
	boolean type(@Param("id") UUID id, @Param("type") ConversationType type);

	@Modifying
	@NativeQuery(value = "UPDATE conversations SET profile = :profile, updated = NOW() WHERE id = :id AND EXISTS (SELECT 1 from members WHERE conversation_id = :id AND user_id = :user_id AND role = :role)")
	int profile(@Param("id") UUID id, @Param("profile") String profile, @Param("user_id") UUID user_id, @Param("role") ConversationRole role);

	@Modifying
	@NativeQuery(value = "UPDATE conversations SET name = :name, updated = NOW() WHERE id = :id AND EXISTS (SELECT 1 from members WHERE conversation_id = :id AND user_id = :user_id AND role = :role)")
	int name(@Param("id") UUID id, @Param("name") String name, @Param("user_id") UUID user_id, @Param("role") ConversationRole role);

	@Modifying
	@NativeQuery(value = "UPDATE conversations SET updated = NOW(), deleted = NOW() WHERE id = :id")
	int deleted(@Param("id") UUID id);
	
	@Modifying
	@NativeQuery(value = "DELETE FROM conversations WHERE WHERE id = :id")
    int delete(@Param("id") UUID id);

	@NativeQuery(value = """
		WITH conversation AS (SELECT conversations.id, conversations.type, conversations.profile, conversations.name, conversations.dispatch, conversations.dispatched, conversations.created, conversations.updated, members.unread FROM conversations INNER JOIN members ON members.conversation_id = conversation.id AND members.user_id = :user_id WHERE members.status <> 'Exited' ORDER BY conversations.dispatched DESC NULLS LAST LIMIT :limit OFFSET :offset), 
		SELECT COALESCE (json_agg(json_build_object(
			'id', conversation.id,
			'type', conversation.type,
			'profile', conversation.profile,
			'name', conversation.name,
			'members', COALESCE(members.data, '[]'::json),
			'messages', COALESCE(messages.data, '[]'::json),
			'dispatch', conversation.dispatch,
			'dispatched', conversation.dispatched,
			'unread', conversation.unread,
			'created', conversation.created,
			'updated', conversation.updated
		) ORDER BY conversation.dispatched DESC NULLS LAST), '[]'::json)::text AS result FROM conversation
		LEFT JOIN LATERAL (SELECT json_agg(json_build_object(
			'id', users.id, 'display_name', users.display_name, 'username', users.username, 'role', members.role
		) ORDER BY users.id) AS data FROM members INNER JOIN users ON users.id = members.user_id WHERE members.conversation_id = conversation.id) AS members ON TRUE
		LEFT JOIN LATERAL (SELECT json_agg(json_build_object(
				'id', message.id, 
				'user_id, message.user_id, 
				'reply_id', message.reply_id, 
				'type', message.type, 
				'content', message.content, 
				'attachments, COALESCE(attachments.data, '[]'::json), 
				'status', message.status, 
				'created', message.created, 
				'updated', message.updated
			) ORDER BY message.created DESC, message.id DESC) AS data 
			FROM (SELECT messages.id, messages.user_id, messages.reply_id, messages.type, messages.content, messages.attachment, messages.status, messages.created, messages.updated FROM messages WHERE messages.conversation_id = :conversation_id AND messages.deleted IS NULL ORDER BY messages.created DESC, messages.id DESC LIMIT :limit OFFSET :offset) AS message
			LEFT JOIN LATERAL (SELECT json_agg(json_build_object(
				'id', attachments.id, 
				'uri', attachments.uri, 
				'name', attachments.name, 
				'mime_type', attachments.mime_type, 
				'extension', attachments.extension, 
				'size', attachments.size, 
				'checksum', attachments.checksum
			) ORDER BY attachments.created DESC, attachments.id DESC) AS data FROM attachments WHERE attachments.message_id = message.id AND message.attachment IS TRUE AND attachment.deleted IS NULL) AS attachment ON TRUE
		) AS messages ON TRUE
	""")
	String conversations(@Param("user_id") UUID user_id, @Param("limit") int limit, @Param("offset") long offset);
}

record UserRequest(
	UUID id,
	String profile,
	String display_name,
	String username,
	String biography,
	String email,
	Instant created
){}

record UserResponse(
	UUID id,
	Instant created
){}

@Repository
interface UserRepository extends ModelRepository<User>{
	@NativeQuery(value = "INSERT INTO users (profile, display_name, username, biography, email, password) VALUES (:profile, :display_name, :username, :biography, :email, :password) RETURNING id, created")
	Optional<UserResponse> user(@Param("profile") String profile, @Param("display_name") String display_name, @Param("username") String username, @Param("biography")String biography, @Param("email") String email, @Param("password") String password);

	@NativeQuery(value = "SELECT * FROM users WHERE email = :email LIMIT 1")
    Optional<User> user(@Param("email") String email);

    @NativeQuery(value = "SELECT * FROM users WHERE id = :id LIMIT 1")
    Optional<User> id(@Param("id") UUID id);

	@Modifying
	@NativeQuery(value = "UPDATE users SET profile = :profile, updated = NOW() WHERE id = :id")
	int profile(@Param("id") UUID id, @Param("profile") String profile);

	@Modifying
	@NativeQuery(value = "UPDATE users SET display_name = :display_name, updated = NOW() WHERE id = :id")
	int display_name(@Param("id") UUID id, @Param("display_name") String display_name);

	@Modifying
	@NativeQuery(value = "UPDATE users SET username = :username, updated = NOW() WHERE id = :id")
	int username(@Param("id") UUID id, @Param("username") String username);

	@Modifying
	@NativeQuery(value = "UPDATE users SET biography = :biography, updated = NOW() WHERE id = :id")
	int biography(@Param("id") UUID id, @Param("biography") String biography);

	@NativeQuery(value = "SELECT EXISTS(SELECT 1 FROM users WHERE LOWER(email) = LOWER(:email))")
    boolean email(@Param("email") String email);

	@Modifying
	@NativeQuery(value = "UPDATE users SET email = :email, updated = NOW() WHERE id = :id")
	int email(@Param("id") UUID id, @Param("email") String email);

	@Modifying
	@NativeQuery(value = "UPDATE users SET password = :password, updated = NOW() WHERE id = :id")
	int password(@Param("id") UUID id, @Param("password") String password);

	@Modifying
	@NativeQuery(value = "UPDATE users SET updated = NOW(), deleted = NOW() WHERE id = :id")
	int deleted(@Param("id") UUID id);
	
	@Modifying
	@NativeQuery(value = "DELETE FROM users WHERE WHERE id = :id")
    int delete(@Param("id") UUID id);
}

record SettingResponse(
	boolean user_id,
	boolean group_notification,
	boolean message_notification,
	boolean reaction_notification,
	Privacy presense,
	Privacy profile,
	Privacy biography,
	Privacy group,
	DisappearingMessage disappearing_message,
	boolean read_receipt,
	Instant updated
){}

@Repository
interface SettingRepository extends ModelRepository<Setting>{
	@NativeQuery(value = "SELECT * FROM settings WHERE user_id = :user_id")
	Optional<SettingResponse> settings(@Param("user_id") UUID user_id);

	@Modifying
	@NativeQuery(value = "UPDATE settings SET group_notification = :group_notification, updated = NOW() WHERE user_id = :user_id")
	int group_notification(@Param("user_id") UUID user_id, @Param("group_notification") boolean group_notification);

	@Modifying
	@NativeQuery(value = "UPDATE settings SET message_notification = :message_notification, updated = NOW() WHERE user_id = :user_id")
	int message_notification(@Param("user_id") UUID user_id, @Param("message_notification") boolean message_notification);

	@Modifying
	@NativeQuery(value = "UPDATE settings SET reaction_notification = :reaction_notification, updated = NOW() WHERE user_id = :user_id")
	int reaction_notification(@Param("user_id") UUID user_id, @Param("reaction_notification") boolean reaction_notification);

	@Modifying
	@NativeQuery(value = "UPDATE settings SET presense = :presense, updated = NOW() WHERE user_id = :user_id")
	int presense(@Param("user_id") UUID user_id, @Param("presense") Privacy presense);

	@Modifying
	@NativeQuery(value = "UPDATE settings SET profile = :profile, updated = NOW() WHERE user_id = :user_id")
	int profile(@Param("user_id") UUID user_id, @Param("profile") Privacy profile);

	@Modifying
	@NativeQuery(value = "UPDATE settings SET biography = :biography, updated = NOW() WHERE user_id = :user_id")
	int biography(@Param("user_id") UUID user_id, @Param("biography") Privacy biography);

	@Modifying
	@NativeQuery(value = "UPDATE settings SET group = :group, updated = NOW() WHERE user_id = :user_id")
	int group(@Param("user_id") UUID user_id, @Param("group") Privacy group);

	@Modifying
	@NativeQuery(value = "UPDATE settings SET disappearing_message = :disappearing_message, updated = NOW() WHERE user_id = :user_id")
	int disappearing_message(@Param("user_id") UUID user_id, @Param("disappearing_message") DisappearingMessage disappearing_message);

	@Modifying
	@NativeQuery(value = "UPDATE settings SET read_receipt = :read_receipt, updated = NOW() WHERE user_id = :user_id")
	int read_receipt(@Param("user_id") UUID user_id, @Param("read_receipt") boolean read_receipt);
}

@Repository
interface SessionRepository extends ModelRepository<Session>{
	@NativeQuery(value = "INSERT INTO sessions (message_id, uri, name, mime_type, extension, size, checksum) VALUES (:message_id, :uri, :name, :mime_type, :extension, :size, :checksum) RETURNING id, created")
	int session(@Param("message_id") UUID message_id, @Param("uri") String uri, @Param("name") String name, @Param("mime_type") String mime_type, @Param("extension") String extension, @Param("size") long size, @Param("checksum") String checksum);
} // CREATE INDEX user_session_idx ON sessions(user_id) WHERE expires < NOW();

@Service
abstract class ModelService<T, R extends ModelRepository<T>>{
	protected final R model_repository;
	protected final CacheManager cache_manager;
	protected final ObjectMapper object_mapper = new ObjectMapper();

	ModelService(R model_repository){
		this.model_repository = model_repository;
		this.cache_manager = null;
	}

	ModelService(R model_repository, CacheManager cache_manager){
        this.model_repository = model_repository;
		this.cache_manager = cache_manager;
    }

    void handler(UUID id, int result){
        Class<T> entity_class = model_repository.entity_class();
        if(result == 0) throw new EntityNotFoundException(entity_class.getSimpleName() + " Not Found");
        else if(result > 1) throw new IncorrectResultSizeDataAccessException(1);
        if(id != null){
            Cache cache = Objects.requireNonNull(cache_manager.getCache(entity_class.getSimpleName()), "Cache '" + entity_class.getSimpleName() + "' Is Not Configured. Consult CachingConfiguration");
            cache.evict(id);
        }
    }
}

@Service
class AttachmentService extends ModelService<Attachment, AttachmentRepository>{
	AttachmentService(AttachmentRepository attachment_repository){super(attachment_repository);}

	@Transactional
	List<UUID> attachment(List<MessageAttachment> message_attachments){return model_repository.attachment(message_attachments);}
	
	@Transactional
	void uri(UUID id, String uri){handler(null, model_repository.uri(id, uri));}
	
	@Transactional
	void checksum(UUID id, String checksum){handler(null, model_repository.checksum(id, checksum));}
	
	@Transactional
	void deleted(UUID id){handler(null, model_repository.deleted(id));}
	
	@Transactional
	void delete(UUID id){handler(null, model_repository.delete(id));}
	
	@Transactional(readOnly = true)
	Slice<AttachmentRequest> conversation_attachments(UUID conversation_id, Pageable pageable){return model_repository.conversation_attachments(conversation_id, pageable);}
}

@Service
class ReactionService extends ModelService<Reaction, ReactionRepository>{
	ReactionService(ReactionRepository reaction_repository){super(reaction_repository);}

	@Transactional
	void reaction(UUID message_id, UUID user_id, String emoji){
		int result = model_repository.reaction(message_id, user_id, emoji);
        if(result != 1) throw new IncorrectResultSizeDataAccessException(1);
	}

	@Transactional
	void emoji(UUID message_id, UUID user_id, String emoji){handler(null, model_repository.emoji(message_id, user_id, emoji));}

	@Transactional
	void delete(UUID message_id, UUID user_id){handler(null, model_repository.delete(message_id, user_id));}

	@Transactional(readOnly = true)
	Slice<ReactionRequest> message_reactions(UUID message_id, Pageable pageable){return model_repository.message_reactions(message_id, pageable);}
}

@Service
class MessageService extends ModelService<Message_, MessageRepository>{
	MessageService(MessageRepository message_repository, CacheManager cache_manager){
		super(message_repository, cache_manager);
	}

	@Transactional
	MessageResponse message(MessageType type, UUID client_id, UUID conversation_id, UUID user_id, UUID reply_id, String content){
		MessageResponse message_response = model_repository.message(type, client_id, conversation_id, user_id, reply_id, content, MessageStatus.Sent).orElseThrow();
		//Cache cache = Objects.requireNonNull(cache_manager.getCache("Message"), "Cache 'Message' Is Not Configured Or Cannot Be Created");
		//cache.put(message.id(), message);
		return message_response;
	}

	@Transactional
	MessageResponse message(MessageType type, UUID client_id, UUID conversation_id, UUID user_id, UUID reply_id, String content, List<UUID> message_attachments){
		MessageResponse message_response = model_repository.message(type, client_id, conversation_id, user_id, reply_id, content, message_attachments.toArray(UUID[]::new), MessageStatus.Sent).orElseThrow();
		//Cache cache = Objects.requireNonNull(cache_manager.getCache("Message"), "Cache 'Message' Is Not Configured Or Cannot Be Created");
		//cache.put(message.id(), message);
		return message_response;
	}

	@Transactional
	void content(UUID id, String content, UUID user_id){handler(id, model_repository.content(id, content, user_id));}

	@Transactional
	void status(UUID id, MessageStatus status){handler(id, model_repository.status(id, status));}

	@Transactional
	void deleted(UUID id, UUID user_id){handler(id, model_repository.deleted(id, user_id));}
	
	@Transactional
    void delete(UUID id){handler(id, model_repository.delete(id));}
}

@Service
class MemberService extends ModelService<Member, MemberRepository>{
	MemberService(MemberRepository member_repository){
		super(member_repository);
	}

	@Transactional
	void member(UUID conversation_id, List<ConversationMember> conversation_members){
		int result = model_repository.member(conversation_id, conversation_members);
        if(result != 1) throw new IncorrectResultSizeDataAccessException(1);
	}

	@Transactional
	boolean member(UUID conversation_id, UUID user_id){return model_repository.member(conversation_id, user_id);}

	@Transactional
	void role(UUID conversation_id, UUID user_id, ConversationRole role){handler(null, model_repository.role(conversation_id, user_id, role));}

	@Transactional
	void unread(UUID conversation_id, UUID user_id, Long unread){handler(null, model_repository.unread(conversation_id, user_id, unread));}

	@Transactional
	void status(UUID conversation_id, UUID user_id, MemberStatus status){handler(null, model_repository.status(conversation_id, user_id, status));}

	@Transactional
	void joined(UUID conversation_id, UUID user_id){handler(null, model_repository.joined(conversation_id, user_id, MemberStatus.Active));}

	@Transactional
	void departed(UUID conversation_id, UUID user_id, MemberStatus status){handler(null, model_repository.departed(conversation_id, user_id, status));}

	@Transactional
	void deleted(UUID conversation_id, UUID user_id, MemberStatus status){handler(null, model_repository.deleted(conversation_id, user_id, status));}
	
	@Transactional
    void delete(UUID conversation_id, UUID user_id){handler(null, model_repository.delete(conversation_id, user_id));}
}

@Service
class ConversationService extends ModelService<Conversation, ConversationRepository>{
	ConversationService(ConversationRepository conversation_repository){super(conversation_repository);}

	@Transactional
	ConversationResponse conversation(ConversationType conversation_type, String profile, String name, MessageType message_type, UUID client_id, UUID user_id, UUID reply_id, String content, List<UUID> message_attachments){
		ConversationResponse conversation_response = model_repository.conversation(conversation_type, profile, name, message_type, client_id, user_id, reply_id, content, message_attachments.toArray(UUID[]::new), MessageStatus.Sent).orElseThrow();
		return conversation_response;
	}

	@Transactional
	int profile(UUID id, String profile, UUID user_id, ConversationRole role){return model_repository.profile(id, profile, user_id, role);}

	@Transactional
	int name(UUID id, String name, UUID user_id, ConversationRole role){return model_repository.name(id, name, user_id, role);}

	@Transactional
	void deleted(UUID id){handler(id, model_repository.deleted(id));}
	
	@Transactional
    void delete(UUID id){handler(id, model_repository.delete(id));}
	
	@Transactional(readOnly = true)
	List<MessageResponse> conversations(UUID user_id, Pageable pageable){
		/*Cache checker = Objects.requireNonNull(cache_manager.getCache("Conversation"), "Cache 'Conversation' Is Not Configured Or Cannot Be Created");
		// use a record to store page, offset and timestamp for the first inital call, any subsequent call must fit within the first one parameter to be able to draw from cache. granted there is a set limit but for continuous scrolling that limit fetched is surpased and requested data isnt reistered in th cache
		// for modified see if updated > timestamp for all those updaed since the last fetch since they are invalidated in the cache by then
		Instant timestamp = checker.get(conversation_id, Instant.class);
		if(timestamp != null){} // call another function
		String result = model_repository.conversations(user_id, pageable.getPageSize(), pageable.getOffset());
		List<MessageResponse> messages = object_mapper.readValue(result, new TypeReference<List<MessageResponse.class>>);
		Cache cache = Objects.requireNonNull(cache_manager.getCache("Message"), "Cache 'Message' Is Not Configured Or Cannot Be Created");
		messages.forEach(message -> cache.put(message.id(), message));
		return messages;*/
		return null;
	}
}

record AuthenticationRequisition(
	@Email(message = "A Valid Email Address Is Required.")
    @NotBlank(message = "Email Is Required.")
	String email,
	//@Size(min = 8, max = 64, message = "Password must be between 8 and 64 characters long.")
    @NotBlank(message = "Password Is Required.")
	String password
){}

record RegistrationRequisition(
	@NotBlank(message = "A Display Name Is Required.")
    String display_name,
	@NotBlank(message = "A Username Is Required.")
    String username,
    String biography,
	@Email(message = "A Valid Email Address Is Required.")
    @NotBlank(message = "Email Is Required.")
	String email,
	//@Size(min = 8, max = 64, message = "Password must be between 8 and 64 characters long.")
    @NotBlank(message = "A Password Is Required.")
	String password
){}

@Service
class UserService extends ModelService<User, UserRepository>{
	private final PasswordEncoder password_encoder;
	
	UserService(UserRepository user_repository, CacheManager cache_manager, PasswordEncoder password_encoder){
		super(user_repository, cache_manager);
		this.password_encoder = password_encoder;
	}

	@Transactional(readOnly = true)
	User sign_in(AuthenticationRequisition requisition){
        User user = model_repository.user(requisition.email()).orElseThrow(() -> new EntityNotFoundException("Email Not Found."));
        boolean authenticated = password_encoder.matches(requisition.password(), user.password());
        if(!authenticated) throw new IllegalArgumentException("Invalid Password");
        Cache cache = Objects.requireNonNull(cache_manager.getCache("User"), "Cache 'User' Is Not Configured. Consult CachingConfiguration");
        cache.put(user.id(), user);
        return user;
    }

	@Transactional
	UserRequest sign_up(RegistrationRequisition requisition, String profile){
		if(model_repository.email(requisition.email())){throw new DataIntegrityViolationException("Email Is Already Registered.");}
        String password = password_encoder.encode(requisition.password());
		UserResponse user_response = model_repository.user(profile, requisition.display_name(), requisition.username(), requisition.biography(), requisition.email(), password).orElseThrow();
		return new UserRequest(user_response.id(), profile, requisition.display_name(), requisition.username(), requisition.biography(), requisition.email(), user_response.created());
	}

	@Transactional
    User user(String email){return model_repository.user(email).orElseThrow();}

    @Cacheable(key = "#id", sync = true, value = "User")
	@Transactional(readOnly = true)
    User id(UUID id){return model_repository.id(id).orElseThrow(() -> new EntityNotFoundException("User Not Found."));}

	@Transactional
	void profile(UUID id, String profile){handler(id, model_repository.profile(id, profile));}

	@Transactional
	void display_name(UUID id, String display_name){handler(id, model_repository.display_name(id, display_name));}

	@Transactional
	void username(UUID id, String username){handler(id, model_repository.username(id, username));}

	@Transactional
	void biography(UUID id, String biography){handler(id, model_repository.biography(id, biography));}

	@Transactional
	void email(UUID id, String email){handler(id, model_repository.email(id, email));}

	@Transactional
	void email_verification(){}

	@Transactional
	void password(UUID id, String password){handler(null, model_repository.profile(id, password));}

	@Transactional
	void deleted(UUID id){handler(id, model_repository.deleted(id));}
	
	@Transactional
    void delete(UUID id){handler(id, model_repository.delete(id));}
}

@Service
class SettingService extends ModelService<Setting, SettingRepository>{
	SettingService(SettingRepository setting_repository){super(setting_repository);}
}

@Service
class SessionService extends ModelService<Session, SessionRepository>{
	SessionService(SessionRepository session_repository){super(session_repository);}
}

@Service
class CloudService{
	private final S3AsyncClient s3_async_client;
	private final S3Client s3_client;
	private final S3Presigner s3_presigner;
	
	CloudService(
		@Value("${cloud.s3.endpoint}") String s3_endpoint,
		@Value("${cloud.s3.access-key}") String access_key,
		@Value("${cloud.s3.secret-key}") String secret_key
	){
		this.s3_async_client = S3AsyncClient.builder().region(Region.US_EAST_1).build();
		this.s3_client = S3Client.builder().endpointOverride(URI.create(s3_endpoint)).region(Region.US_EAST_1).credentialsProvider(DefaultCredentialsProvider.create()).forcePathStyle(true).build();
		this.s3_presigner = S3Presigner.builder().region(Region.US_EAST_1).credentialsProvider(DefaultCredentialsProvider.create()).build();
	}
	
	void create_bucket(String bucket_name){
		/*CreateBucketRequest create_bucket_request = CreateBucketRequest.builder().bucket(bucket_name).build();
		CompletableFuture<CreateBucketResponse> create_bucket_response = s3_async_client.createBucket(create_bucket_request);
        return create_bucket_response.thenCompose(resp -> {
            S3AsyncWaiter s3Waiter = s3_async_client.waiter();
            HeadBucketRequest bucketRequestWait = HeadBucketRequest.builder().bucket(bucket_name).build();
            CompletableFuture<WaiterResponse<HeadBucketResponse>> waiterResponseFuture =
                s3Waiter.waitUntilBucketExists(bucketRequestWait);
            return waiterResponseFuture.thenAccept(waiterResponse -> {
                waiterResponse.matched().response().ifPresent(headBucketResponse -> {
                    logger.info(bucketName + " is ready");
                });
            });
        }).whenComplete((resp, ex) -> {
            if (ex != null) {
                throw new RuntimeException("Failed to create bucket", ex);
            }
        });*/
	}
	
	void delete_bucket(){
	}
	
	String checksum(MultipartFile file, String algorithm) throws NoSuchAlgorithmException, IOException{
		MessageDigest message_digest = MessageDigest.getInstance(algorithm);
		try(InputStream input_stream = file.getInputStream(); DigestInputStream digest_input_stream = new DigestInputStream(input_stream, message_digest)){
			byte[] bytes = new byte[8192];
			while(digest_input_stream.read(bytes) != -1);
		}
		return HexFormat.of().formatHex(message_digest.digest());
	}
	
	boolean checksum_verification(MultipartFile file, String algorithm, String checksum) throws NoSuchAlgorithmException, IOException{
		MessageDigest message_digest = MessageDigest.getInstance(algorithm);
		try(InputStream input_stream = file.getInputStream(); DigestInputStream digest_input_stream = new DigestInputStream(input_stream, message_digest)){
			byte[] bytes = new byte[8192];
			while(digest_input_stream.read(bytes) != -1);
		}
		byte[] bytes = message_digest.digest();
		byte[] checksum_bytes = HexFormat.of().parseHex(checksum);
		return MessageDigest.isEqual(bytes, checksum_bytes);
	}
	
	String[] upload(MultipartFile file, String bucket){
		try{
            String file_name = UUID.randomUUID().toString() + file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));
            PutObjectRequest put_object_request = PutObjectRequest.builder().bucket(bucket).key(file_name).checksumAlgorithm(ChecksumAlgorithm.SHA256).contentType(file.getContentType()).build();
            PutObjectResponse put_object_response = this.s3_client.putObject(put_object_request, software.amazon.awssdk.core.sync.RequestBody.fromInputStream(file.getInputStream(), file.getSize()));
            return new String[] {"https://supabase.co" + "/storage/v1/object/public/profile/" + file_name, put_object_response.checksumSHA256()};
        } catch(Exception exception){
            throw new RuntimeException(exception);
        }
        /*if(request.profile().isEmpty()){/*Generate an image with their initials/}
            // Swap out "your-project-id" with your actual Supabase URL prefix
            profile = "https://supabase.co" + "/storage/v1/object/public/profile/" + file_name;
		*/
    }

    Resource download(String bucket, String file_name){
        GetObjectRequest get_object_request = GetObjectRequest.builder().bucket(bucket).key(file_name).checksumMode(ChecksumMode.ENABLED).build();
        ResponseInputStream<GetObjectResponse> response_input_stream = this.s3_client.getObject(get_object_request);
        GetObjectResponse get_object_response = response_input_stream.response();
        return new InputStreamResource(response_input_stream);
    }

    String presigned_url(String bucket, String file_name){
        GetObjectRequest get_object_request = GetObjectRequest.builder().bucket(bucket).key(file_name).checksumMode(ChecksumMode.ENABLED).build();
        GetObjectPresignRequest presign_request = GetObjectPresignRequest.builder().signatureDuration(Duration.ofMinutes(15)).getObjectRequest(get_object_request).build();
        PresignedGetObjectRequest presigned_request = s3_presigner.presignGetObject(presign_request);
        return presigned_request.url().toString();
    }
}

class UserDetails_ implements UserDetails{
	private final User user;
	
	UserDetails_(User user){this.user = user;}

	User user(){return this.user;}
	
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities(){return List.of(new SimpleGrantedAuthority("ROLE_"));}

	@Override
	public String getPassword(){return this.user.password();}

	@Override
	public String getUsername(){return this.user.email();}
}

@Component
class UserDetailsService_ implements UserDetailsService{
	private final UserRepository user_repository;
	
	UserDetailsService_(UserRepository user_repository){this.user_repository = user_repository;}
	
	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException{
		User user = user_repository.user(email).orElseThrow(() -> new UsernameNotFoundException("User Not Found With Email: " + email));
		return new UserDetails_(user);
	}
}

@Component
class JsonWebToken{
	private final int access_expiration, refresh_expiration, verification_expiration;
	private final SecretKey access_secret_key, refresh_secret_key, verification_secret_key;
	
	JsonWebToken(
		@Value("${jwt.access-secret}") String access_jwt_secret,
		@Value("${jwt.access-expiration}") int access_expiration,
		@Value("${jwt.refresh-secret}") String refresh_jwt_secret,
		@Value("${jwt.refresh-expiration}") int refresh_expiration,
		@Value("${jwt.verification-secret}") String verification_jwt_secret,
		@Value("${jwt.verification-expiration}") int verification_expiration
	){
        this.access_secret_key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(access_jwt_secret));
        this.access_expiration = access_expiration;
        this.refresh_secret_key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(refresh_jwt_secret));
        this.refresh_expiration = refresh_expiration;
		this.verification_secret_key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(verification_jwt_secret));
        this.verification_expiration = verification_expiration;
	}

    String[] cookie_token(HttpServletRequest request){
		String access_token = null, refresh_token = null;
		Cookie[] request_cookie = request.getCookies();
		if(request_cookie == null) return new String[]{null, null};
		for(Cookie cookie: request_cookie){
			if(cookie.getName().equals("access_token")) access_token = cookie.getValue();
			if(cookie.getName().equals("refresh_token")) refresh_token = cookie.getValue();
		}
		return new String[]{access_token, refresh_token};
	}

    String[] generate_token(String username, String role){
		Instant instant = Instant.now();
        String jwt_access = Jwts.builder().subject(username).issuer("_HARMONIA_").id(UUID.randomUUID().toString()).issuedAt(Date.from(instant)).expiration(Date.from(instant.plus(access_expiration, ChronoUnit.MINUTES))).claim("role", role).signWith(access_secret_key).compact();
        String jwt_refresh = Jwts.builder().subject(username).issuer("_HARMONIA_").id(UUID.randomUUID().toString()).issuedAt(Date.from(instant)).expiration(Date.from(instant.plus(refresh_expiration, ChronoUnit.MINUTES))).claim("role", role).signWith(refresh_secret_key).compact(); // refresh token shouldnt contain role
        return new String[]{jwt_access, jwt_refresh};
    }

	Claims access_claims(String token){return Jwts.parser().verifyWith(access_secret_key).build().parseSignedClaims(token).getPayload();}

    String access_subject(String token){return Jwts.parser().verifyWith(access_secret_key).build().parseSignedClaims(token).getPayload().getSubject();}

	String access_role(String token){return Jwts.parser().verifyWith(access_secret_key).build().parseSignedClaims(token).getPayload().get("role", String.class);}

	Claims refresh_claims(String token){return Jwts.parser().verifyWith(refresh_secret_key).build().parseSignedClaims(token).getPayload();}

	String refresh_subject(String token){return Jwts.parser().verifyWith(refresh_secret_key).build().parseSignedClaims(token).getPayload().getSubject();}

	String refresh_role(String token){return Jwts.parser().verifyWith(refresh_secret_key).build().parseSignedClaims(token).getPayload().get("role", String.class);}

	boolean validate_refresh(String token){
		try{
			Jwts.parser().verifyWith(refresh_secret_key).requireIssuer("_HARMONIA_").build().parseSignedClaims(token).getPayload();
            return true;
		} catch(JwtException | IllegalArgumentException exception){
			return false;
		}
	}

    String verification_token(String subject){
		Instant instant = Instant.now();
		return Jwts.builder().subject(subject).issuer("_HARMONIA_").id(UUID.randomUUID().toString()).issuedAt(Date.from(instant)).expiration(Date.from(instant.plus(verification_expiration, ChronoUnit.MINUTES))).claim("verification_key", "Verification").signWith(verification_secret_key).compact();
	}

	Claims verification_claims(String token){return Jwts.parser().verifyWith(verification_secret_key).build().parseSignedClaims(token).getPayload();}

    String verification_subject(String token){
        Claims claims = Jwts.parser().verifyWith(verification_secret_key).build().parseSignedClaims(token).getPayload();
        if(!claims.get("verification_key").equals("Verification")) throw new IllegalArgumentException("Invalid Token Detected");
        return claims.getSubject();
    }
}

/*@Component
class ChannelInterceptor_ implements ChannelInterceptor{
    @Override
    public Message<?> preSend(@NotNull Message<?> message, @NotNull MessageChannel message_channel){
        StompHeaderAccessor stomp_head_accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if(stomp_head_accessor == null) throw new AccessDeniedException("Invalid STOMP Message");
		if(StompCommand.CONNECT.equals(stomp_head_accessor.getCommand())){
			Principal principal = stomp_head_accessor.getUser();
			if(principal == null) throw new AccessDeniedException("Unauthorized STOMP Connection");
		}
        return message;
    } //add another one for the subscribe frame and any ther functionality that wont sloe down for the send frame

    @Override
    public void postSend(@NotNull Message<?> message, @NotNull MessageChannel message_channel, boolean sent){
    }

    @Override
    public void afterSendCompletion(@NotNull Message<?> message, @NotNull MessageChannel message_channel, boolean sent, Exception exception){
    }
}*/

@Component
class HandshakeInterceptor_ implements HandshakeInterceptor{
	private final UserDetailsService_ user_details_service;
	private final JsonWebToken json_web_token;

	
	HandshakeInterceptor_(UserDetailsService_ user_details_service, JsonWebToken json_web_token){
		this.user_details_service 	= user_details_service;
		this.json_web_token 		= json_web_token;
	}

	@Override
	public boolean beforeHandshake(@NotNull ServerHttpRequest server_request, @NotNull ServerHttpResponse server_response, @NotNull WebSocketHandler web_socket_handler, @NotNull Map<String, Object> attributes) throws Exception{
		if(server_request instanceof ServletServerHttpRequest servlet_request){
			HttpServletRequest http_request = servlet_request.getServletRequest();
			String[] jwt_token = json_web_token.cookie_token(http_request);
			if(jwt_token[0] == null){
				server_response.setStatusCode(HttpStatus.UNAUTHORIZED);
				return false;
			}
			String subject = null;
			try{
				subject = json_web_token.access_subject(jwt_token[0]);
			} catch(JwtException exception){
				server_response.setStatusCode(HttpStatus.UNAUTHORIZED);
				return false;
			}
			UserDetails user_details = user_details_service.loadUserByUsername(subject);
			UsernamePasswordAuthenticationToken authentication_token = new UsernamePasswordAuthenticationToken(user_details, null, user_details.getAuthorities());
			SecurityContextHolder.getContext().setAuthentication(authentication_token);
			attributes.put("user_detail", user_details);
			return true;
		}
		return false;
	}

	// ... (implement afterHandshake and extractJwtFromCookie methods)
	@Override
	public void afterHandshake(@NotNull ServerHttpRequest isServerRequest, @NotNull ServerHttpResponse isServerResponse, @NotNull WebSocketHandler isWebSocketHandler, Exception isException){
		// You might want to log the exception if there's an error after a successful handshake
		if (isException != null) {
			System.err.println("Error during WebSocket handshake after completion: " + isException.getMessage());
		}
	}
}

record SocketResponse<T>(
	int status,
	UUID client_id,
	T response
){}

@Component
class WebSocketHandler_ extends TextWebSocketHandler {
	private final ReactionService reaction_service;
	private final MessageService message_service;
	private final MemberService member_service;
	private final ConversationService conversation_service;
	private final ObjectMapper object_mapper;
	private final Map<UUID, WebSocketSession> socket_sessions;

	WebSocketHandler_(
		ReactionService reaction_service,
		MessageService message_service,
		MemberService member_service,
		ConversationService conversation_service,
		ObjectMapper object_mapper
	){
		this.reaction_service 		= reaction_service;
		this.message_service 		= message_service;
		this.member_service 		= member_service;
		this.conversation_service 	= conversation_service;
		this.object_mapper			= object_mapper;
		this.socket_sessions 		= new ConcurrentHashMap<>();
	}

	@Override
	public void afterConnectionEstablished(WebSocketSession socket_session){
		User user = null;
		if(socket_session.getPrincipal() instanceof Authentication authentication && authentication.getPrincipal() instanceof UserDetails_ user_details) user = user_details.user();
		else throw new IllegalStateException("Invalid Object");
		socket_sessions.put(user.id(), socket_session);
	}

	@Override
	protected void handleTextMessage(WebSocketSession socket_session, TextMessage text_message) throws Exception {
		JsonNode frame = object_mapper.readTree(text_message.getPayload());
		if(!frame.get("socket_request").isString() || frame.get("socket_request").asString("").isBlank() || !frame.get("client_id").isString() || frame.get("client_id").asString("").isBlank() || !frame.get("conversation_members").isArray() || frame.get("conversation_members").isEmpty()){
			socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<>(400, null, null))));
			return;
		}
		UUID client_id = UUID.fromString(frame.get("client_id").asString());
		ConversationMember conversation_member = object_mapper.convertValue(frame.get("conversation_members").get(0), ConversationMember.class);
		SocketRequest socket_request = SocketRequest.valueOf(frame.get("socket_request").asString());
		if(socket_request != SocketRequest.conversation_create && !member_service.member(UUID.fromString(frame.get("conversation_id").asString()), conversation_member.user_id())){
			socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<String>(HttpStatus.FORBIDDEN.value(), client_id, HttpStatus.FORBIDDEN.getReasonPhrase()))));
			return;
		}
		switch(socket_request){
			case conversation_create:{
				String[] keys = {"conversation_type", "conversation_profile", "conversation_name", "message_type", "message_reply", "message_content", "message_attachments"};
				for(int ordinal = 0; ordinal < 7; ordinal++){
					String key = keys[ordinal];
					if(ordinal == 6){
						if(!frame.get(key).isArray()){
							socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<String>(HttpStatus.BAD_REQUEST.value(), client_id, HttpStatus.BAD_REQUEST.getReasonPhrase()))));
							return;
						}
					} else{
						if(!frame.get(key).isString() || frame.get(key).asString("").isBlank()){
							socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<String>(HttpStatus.BAD_REQUEST.value(), client_id, HttpStatus.BAD_REQUEST.getReasonPhrase()))));
							return;
						}
					}
				}
				ConversationResponse conversation_response = conversation_service.conversation(ConversationType.valueOf(frame.get("conversation_type").asString()), frame.get("conversation_profile").asString(), frame.get("conversation_name").asString(), MessageType.valueOf(frame.get("message_type").asString()), client_id, conversation_member.user_id(), UUID.fromString(frame.get("message_reply").asString()), frame.get("message_content").asString(), object_mapper.convertValue(frame.get("message_attachments"), new TypeReference<List<UUID>>(){}));
				member_service.member(conversation_response.conversation_id(), object_mapper.convertValue(frame.get("conversation_members"), new TypeReference<List<ConversationMember>>(){}));
				socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<>(HttpStatus.CREATED.value(), client_id, conversation_response))));
				break;
			}
			case conversation_invite:{
				boolean bad_request = false;
				String[] keys = {"conversation_id", "conversation_type", "conversation_members"};
				for(int ordinal = 0; ordinal < 3; ordinal++){
					String key = keys[ordinal];
					if(ordinal == 2 && frame.get(key).size() == 1) bad_request = true;
					else if(!frame.get(key).isString() || frame.get(key).asString("").isBlank() || (ordinal == 1 && ConversationType.valueOf(frame.get(key).asString()) != ConversationType.Group)) bad_request = true;
					if(bad_request){
						socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<String>(HttpStatus.BAD_REQUEST.value(), client_id, HttpStatus.BAD_REQUEST.getReasonPhrase()))));
						return;
					}
				}
				member_service.member(UUID.fromString(frame.get("conversation_id").asString()), object_mapper.convertValue(frame.get("conversation_members"), new TypeReference<List<ConversationMember>>(){}));
				socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<>(HttpStatus.NO_CONTENT.value(), client_id, null))));
				break;
			}
			case conversation_join:{
				if(!frame.get("conversation_id").isString() || frame.get("conversation_id").asString("").isBlank()){
					socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<String>(HttpStatus.BAD_REQUEST.value(), client_id, HttpStatus.BAD_REQUEST.getReasonPhrase()))));
					return;
				}
				member_service.joined(UUID.fromString(frame.get("conversation_id").asString()), conversation_member.user_id());
				socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<>(HttpStatus.NO_CONTENT.value(), client_id, null))));
				break;
			}
			case conversation_leave:{
				if(!frame.get("conversation_id").isString() || frame.get("conversation_id").asString("").isBlank()){
					socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<String>(HttpStatus.BAD_REQUEST.value(), client_id, HttpStatus.BAD_REQUEST.getReasonPhrase()))));
					return;
				}
				member_service.departed(UUID.fromString(frame.get("conversation_id").asString()), conversation_member.user_id(), conversation_member.status());
				socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<>(HttpStatus.NO_CONTENT.value(), client_id, null))));
				break;
			}
			case conversation_name:{
				String[] keys = {"conversation_id", "conversation_name"};
				for(int ordinal = 0; ordinal < 2; ordinal++){
					if(!frame.get(keys[ordinal]).isString() || frame.get(keys[ordinal]).asString("").isBlank()){
						socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<String>(HttpStatus.BAD_REQUEST.value(), client_id, HttpStatus.BAD_REQUEST.getReasonPhrase()))));
						return;
					}
				}
				conversation_service.name(UUID.fromString(frame.get("conversation_id").asString()), frame.get("conversation_name").asString(), conversation_member.user_id(), conversation_member.role()); //to make it easy for yourself always place the user info as the first entry for the members part
				socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<>(HttpStatus.NO_CONTENT.value(), client_id, null))));
				break;
			}
			case conversation_profile:{
				String[] keys = {"conversation_id", "conversation_profile"};
				for(int ordinal = 0; ordinal < 2; ordinal++){
					if(!frame.get(keys[ordinal]).isString() || frame.get(keys[ordinal]).asString("").isBlank()){
						socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<String>(HttpStatus.BAD_REQUEST.value(), client_id, HttpStatus.BAD_REQUEST.getReasonPhrase()))));
						return;
					}
				}
				conversation_service.profile(UUID.fromString(frame.get("conversation_id").asString()), frame.get("conversation_profile").asString(), conversation_member.user_id(), conversation_member.role());
				socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<>(HttpStatus.NO_CONTENT.value(), client_id, null))));
				break;
			}
			case member_remove:{
				List<ConversationMember> conversation_members = object_mapper.convertValue(frame.get("conversation_members"), new TypeReference<List<ConversationMember>>(){});
				if(conversation_members.size() != 2){
					socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<String>(HttpStatus.BAD_REQUEST.value(), client_id, HttpStatus.BAD_REQUEST.getReasonPhrase()))));
					return;
				}
				conversation_member = conversation_members.get(1);
				member_service.departed(UUID.fromString(frame.get("conversation_id").asString()), conversation_member.user_id(), conversation_member.status());
				break;
			}
			case member_role:{
				if(!frame.get("conversation_id").isString() || frame.get("conversation_id").asString("").isBlank()){
					socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<String>(HttpStatus.BAD_REQUEST.value(), client_id, HttpStatus.BAD_REQUEST.getReasonPhrase()))));
					return;
				}
				member_service.role(UUID.fromString(frame.get("conversation_id").asString()), conversation_member.user_id(), conversation_member.role());
				socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<>(HttpStatus.NO_CONTENT.value(), client_id, null))));
				break;
			}
			case message_edit:{
				String[] keys = {"message_id", "message_content"};
				for(int ordinal = 0; ordinal < 2; ordinal++){
					if(!frame.get(keys[ordinal]).isString() || frame.get(keys[ordinal]).asString("").isBlank()){
						socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<String>(HttpStatus.BAD_REQUEST.value(), client_id, HttpStatus.BAD_REQUEST.getReasonPhrase()))));
						return;
					}
				}
				message_service.content(UUID.fromString(frame.get("message_id").asString()), frame.get("message_content").asString(), conversation_member.user_id());
				socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<>(HttpStatus.NO_CONTENT.value(), client_id, null))));
				break;
			}
			case message_delete:{
				if(!frame.get("message_id").isString() || frame.get("message_id").asString("").isBlank()){
					socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<String>(HttpStatus.BAD_REQUEST.value(), client_id, HttpStatus.BAD_REQUEST.getReasonPhrase()))));
					return;
				}
				message_service.deleted(UUID.fromString(frame.get("message_id").asString()), conversation_member.user_id());
				socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<>(HttpStatus.NO_CONTENT.value(), client_id, null))));
				break;
			}
			case message_receive:{ // SHould be automatic, modify the fetch query to auto update it if when fetching it is sent then mark as delivered
				if(!frame.get("message_id").isString() || frame.get("message_id").asString("").isBlank()){
					socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<String>(HttpStatus.BAD_REQUEST.value(), client_id, HttpStatus.BAD_REQUEST.getReasonPhrase()))));
					return;
				}
				message_service.status(UUID.fromString(frame.get("message_id").asString()), MessageStatus.Delivered);
				socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<>(HttpStatus.NO_CONTENT.value(), client_id, null))));
				break;
			}
			case message_send:{
				if(!frame.get("message_attachments").isArray()){
					//return new SocketResponse<Integer>(SocketRequest.gateway_error, frame.client_id(), HttpStatus.BAD_REQUEST.value());
				}
				MessageResponse message_response = null;
				List<UUID> message_attachments = object_mapper.convertValue(frame.get("message_attachments"), new TypeReference<List<UUID>>(){});
				if(message_attachments.size() > 0){
					message_response = message_service.message(MessageType.valueOf(frame.get("message_type").asString()), client_id, UUID.fromString(frame.get("conversation_id").asString()), conversation_member.user_id(), UUID.fromString(frame.get("message_reply").asString()), frame.get("message_content").asString(), message_attachments);
				} else{
					message_response = message_service.message(MessageType.valueOf(frame.get("message_type").asString()), client_id, UUID.fromString(frame.get("conversation_id").asString()), conversation_member.user_id(), UUID.fromString(frame.get("message_reply").asString()), frame.get("message_content").asString());
				}
				socket_session.sendMessage(null);
				//return new SocketResponse<>(SocketRequest.message_receive, client_id, message_response);
			}
			case message_react:{
				if(frame.get("message_reaction").asString("").isBlank()){}
				reaction_service.reaction(UUID.fromString(frame.get("message_id").asString()), conversation_member.user_id(), frame.get("message_reaction").asString());
				socket_session.sendMessage(new TextMessage(object_mapper.writeValueAsString(new SocketResponse<>(HttpStatus.NO_CONTENT.value(), client_id, null))));
				break;
			}
			case typing_start:{
				break;
			}
			case typing_stop:{
				break;
			}
			default:{
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Request, Invalid Frame.");
			}
		}
	}

	@Override
    public void afterConnectionClosed(WebSocketSession socket_session, CloseStatus close_status) {
        User user = null;
		if(socket_session.getPrincipal() instanceof UserDetails_ user_details) user = user_details.user();
		else throw new IllegalStateException("Invalid Object");
        socket_sessions.remove(user.id());
    }

	/*private void handleSendMessage(WebSocketSession sender, JsonNode json) throws Exception {
        String recipientId = json.get("recipientId").asText();
        String content = json.get("content").asText();

        // Save to PostgreSQL here...

        // Send directly to the recipient if they are online
        WebSocketSession recipientSession = socket_sessions.get(recipientId);
        if (recipientSession != null && recipientSession.isOpen()) {
            recipientSession.sendMessage(new TextMessage(json.toString()));
        }
    }*/
}

@Configuration
@EnableWebSocket
class WebSocketConfiguration implements WebSocketConfigurer{
	private final HandshakeInterceptor_ handshake_interceptor;
	private final WebSocketHandler_ websocket_handler;

	WebSocketConfiguration(
		HandshakeInterceptor_ handshake_interceptor,
		WebSocketHandler_ websocket_handler
	){
		this.handshake_interceptor 	= handshake_interceptor;
		this.websocket_handler 		= websocket_handler;
	}

	@Override
	public void registerWebSocketHandlers(WebSocketHandlerRegistry websocket_handler_registry){
		websocket_handler_registry.addHandler(websocket_handler, "/socket").addInterceptors(handshake_interceptor).setAllowedOrigins("http://localhost:3000");
	}
}

@Component
class AuthenticationEntryPoint_ implements AuthenticationEntryPoint{
	private final ObjectMapper object_mapper;

	AuthenticationEntryPoint_(ObjectMapper object_mapper){this.object_mapper = object_mapper;}

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authentication_exception) throws IOException, ServletException{
		ProblemDetail problem_detail = ProblemDetail.forStatus(HttpServletResponse.SC_UNAUTHORIZED);
		problem_detail.setTitle("Unauthorized");
		problem_detail.setDetail("Authentication Is Required To Access This Resource.");
		problem_detail.setProperty("Path", request.getRequestURI());
		response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		object_mapper.writeValue(response.getOutputStream(), problem_detail);
	}
}

@Component
class AuthenticationFilter extends OncePerRequestFilter{
	private final UserDetailsService_ user_details_service;
	private final JsonWebToken jwt;

	AuthenticationFilter(UserDetailsService_ user_details_service, JsonWebToken jwt){
		this.user_details_service 	= user_details_service;
		this.jwt 					= jwt;
	}

	@Override
	public void doFilterInternal(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull FilterChain filter_chain) throws IOException, ServletException {
		try{
			String access_token = jwt.cookie_token(request)[0];
			if(access_token == null){
				filter_chain.doFilter(request, response);
				return;
			}
			String username = jwt.access_subject(access_token);
			UserDetails user_details = user_details_service.loadUserByUsername(username);
			String role = jwt.access_role(access_token);
			GrantedAuthority granted_authority = new SimpleGrantedAuthority("ROLE_" + role);
			List<GrantedAuthority> authority = List.of(granted_authority);
			UsernamePasswordAuthenticationToken authentication_token = new UsernamePasswordAuthenticationToken(user_details, null, authority);
			SecurityContextHolder.getContext().setAuthentication(authentication_token);
		} catch(Exception exception){
			SecurityContextHolder.clearContext();
			request.setAttribute("jakarta.servlet.error.exception", exception);
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized Access.");
			return;
		}
		filter_chain.doFilter(request, response);
	}
}

@Configuration
@EnableMethodSecurity
@EnableWebSocketSecurity
@EnableWebSecurity
class WebSecurityConfiguration{
	private final UserDetailsService_ user_details_service;
	private final AuthenticationFilter authentication_filter;
	private final AuthenticationEntryPoint_ authentication_entry_point;

	WebSecurityConfiguration(
		UserDetailsService_ user_details_service,
		AuthenticationFilter authentication_filter,
		AuthenticationEntryPoint_ authentication_entry_point
	){
		this.user_details_service 			= user_details_service;
		this.authentication_filter 			= authentication_filter;
		this.authentication_entry_point 	= authentication_entry_point;
	}

	@Bean
	AuthenticationManager authentication_manager() throws Exception{
		DaoAuthenticationProvider authentication_provider = new DaoAuthenticationProvider(user_details_service);
		authentication_provider.setPasswordEncoder(password_encoder());
		return new ProviderManager(authentication_provider);
	}

	@Bean
	PasswordEncoder password_encoder(){
		return new BCryptPasswordEncoder();
	}
	
	@Bean
	CorsConfigurationSource cors_configuration_source(){
		CorsConfiguration cors_configuration = new CorsConfiguration();
		cors_configuration.setAllowedOrigins(List.of("http://localhost:3000", "https://yourfrontend.com")); // for allowed origins it's CRITICAL that you specify your exact frontend URL (No wildcards '*')
		cors_configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
		cors_configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Requested-With", "Accept", "Origin", "X-CSRF-Token"));
        cors_configuration.setExposedHeaders(List.of("Content-Disposition", "X-RateLimit-Limit", "X-RateLimit-Remaining", "X-Total-Count")); // CRITICAL: Expose headers if your frontend needs to read tokens or pagination from headers
		cors_configuration.setAllowCredentials(Boolean.TRUE);
		cors_configuration.setMaxAge(Duration.ofDays(1));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cors_configuration);
        return source;
    }

	@Bean
	SecurityFilterChain security_filter_chain(HttpSecurity http, AuthenticationManager authentication_manager) throws Exception{
		http.csrf(AbstractHttpConfigurer::disable).cors(cors -> cors.configurationSource(cors_configuration_source())).exceptionHandling(exception -> exception.authenticationEntryPoint(authentication_entry_point)).formLogin(AbstractHttpConfigurer::disable).httpBasic(AbstractHttpConfigurer::disable)
		.authorizeHttpRequests(request->request.requestMatchers("/socket", "/sign-in", "/sign-up", "/refresh", "/test").permitAll().anyRequest().authenticated()).addFilterBefore(authentication_filter, UsernamePasswordAuthenticationFilter.class).sessionManagement(isSessionManagement->isSessionManagement.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
		.headers(isHeaders->isHeaders.cacheControl(HeadersConfigurer.CacheControlConfig::disable).contentSecurityPolicy(isCSP->isCSP.policyDirectives("default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline'; img-src 'self' data:;")).frameOptions(HeadersConfigurer.FrameOptionsConfig::deny)
		.contentTypeOptions(Customizer.withDefaults()).xssProtection(isXss->isXss.headerValue(XXssProtectionHeaderWriter.HeaderValue.ENABLED_MODE_BLOCK)).httpStrictTransportSecurity(isHstsConfig->isHstsConfig.includeSubDomains(true).maxAgeInSeconds(31536000)));
		return http.build();
	}
}

enum SocketRequest{
	conversation_create,
	conversation_invite,
	conversation_join,
	conversation_leave,
	conversation_name,
	conversation_profile,
	member_remove,
	member_role,
	message_edit,
	message_delete,
	message_receive,
	message_send,
	message_react,
	typing_start,
	typing_stop,
	gateway_error,
	handler
}

enum UserRequest_{
	id,
	profile,
	display_name,
	username,
	biography,
	email,
	email_verification,
	password,
	deleted
}

record UserFrame(
	UserRequest_ user_request,
	String display_name, //?? handle
	String username,
	String biography,
	String email,
	String password
){}

class MessagingException extends RuntimeException{
	private final UUID client_id;
	private final int result;
	private final HttpStatus status;

	MessagingException(String message, UUID client_id, int result, HttpStatus status){
		super(message);
		this.client_id 	= client_id;
		this.result 	= result;
		this.status 	= status;
	}

	MessagingException(String message, UUID client_id, int result){this(message, client_id, result, null);}

	MessagingException(String message, UUID client_id, HttpStatus status){this(message, client_id, -1, status);}

	UUID client_id(){return this.client_id;}

	Integer result(){return this.result;}

	int status(){return this.status.value();}
}

@RestController //Scala part can be use to concurrently sort the data into a nice json, for example post has to fetch media return a json where the media for each post is nested
class Controller_{
	private final AuthenticationManager authentication_manager;
	private final JsonWebToken json_web_token;
	private final AttachmentService attachment_service;
	private final UserService user_service;
	private final SessionService session_service;
	private final CloudService cloud_service;
	
	Controller_(
		AuthenticationManager authentication_manager,
		JsonWebToken json_web_token,
		AttachmentService attachment_service,
		UserService user_service,
		SessionService session_service,
		CloudService cloud_service
	){
		this.authentication_manager 		= authentication_manager;
		this.json_web_token 				= json_web_token;
		this.attachment_service 			= attachment_service;
		this.user_service 					= user_service;
		this.session_service 				= session_service;
		this.cloud_service 					= cloud_service;
	}
	
	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE, value = "/sign-in")
	ResponseEntity<UserRequest> sign_in(@RequestBody @Valid AuthenticationRequisition requisition, HttpServletResponse response){
		User user = null;
		Authentication authentication = authentication_manager.authenticate(new UsernamePasswordAuthenticationToken(requisition.email(), requisition.password()));
		SecurityContextHolder.getContext().setAuthentication(authentication);
		if(authentication.getPrincipal() instanceof UserDetails_ user_details) user = user_details.user();
		else throw new IllegalStateException("Invalid Object");
		String[] json_web_tokens = json_web_token.generate_token(authentication.getName(), "USER");
		ResponseCookie access_cookie = ResponseCookie.from("access_token", json_web_tokens[0]).httpOnly(true).maxAge(1800).path("/").sameSite("Strict").secure(true).build();
        ResponseCookie refresh_cookie = ResponseCookie.from("refresh_token", json_web_tokens[1]).httpOnly(true).maxAge(1800).path("/refresh").sameSite("Strict").secure(true).build();
        response.addHeader(HttpHeaders.SET_COOKIE, access_cookie.toString());
        response.addHeader(HttpHeaders.SET_COOKIE, refresh_cookie.toString());
		return ResponseEntity.ok().body(new UserRequest(user.id(), user.profile(), user.display_name(), user.username(), user.biography(), user.email(), user.created()));
	}

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE, value = "/sign-up")
	ResponseEntity<UserRequest> sign_up(@ModelAttribute @Valid RegistrationRequisition requisition, @RequestParam("profile") MultipartFile profile, HttpServletResponse response){
        String[] cloud_upload = new String[2];
        if(!profile.isEmpty()) cloud_upload = cloud_service.upload(profile, "user_profile");
		else cloud_upload[0] = "";
        UserRequest user_request = user_service.sign_up(requisition, cloud_upload[0]);
		String[] json_web_tokens = json_web_token.generate_token(user_request.email(), "USER");
		ResponseCookie access_cookie = ResponseCookie.from("access_token", json_web_tokens[0]).httpOnly(true).maxAge(1800).path("/").sameSite("Strict").secure(true).build();
		ResponseCookie refresh_cookie = ResponseCookie.from("refresh_token", json_web_tokens[1]).httpOnly(true).maxAge(1800).path("/refresh").sameSite("Strict").secure(true).build();
		response.addHeader(HttpHeaders.SET_COOKIE, access_cookie.toString());
		response.addHeader(HttpHeaders.SET_COOKIE, refresh_cookie.toString());
        return ResponseEntity.ok().body(user_request);
	}

	@PostMapping(value = "/refresh")
    ResponseEntity<Void> refresh(@CookieValue(name = "refresh_token", required = true) String refresh_token, HttpServletResponse response){
        if(refresh_token == null || !json_web_token.validate_refresh(refresh_token)) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized Request");
		String[] json_web_tokens = json_web_token.generate_token(json_web_token.refresh_subject(refresh_token), json_web_token.refresh_role(refresh_token));
		ResponseCookie access_cookie = ResponseCookie.from("access_token", json_web_tokens[0]).httpOnly(true).maxAge(86400).path("/").sameSite("Strict").secure(true).build();
		ResponseCookie refresh_cookie = ResponseCookie.from("refresh_token", json_web_tokens[1]).httpOnly(true).maxAge(86400).path("/refresh").sameSite("Strict").secure(true).build();
		response.addHeader(HttpHeaders.SET_COOKIE, access_cookie.toString());
		response.addHeader(HttpHeaders.SET_COOKIE, refresh_cookie.toString());
		return ResponseEntity.noContent().build();
	}
	
	record ConversationProfile(String url){}
	
	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE, value = "/conversation-profile")
	ResponseEntity<ConversationProfile> conversation_profile(@RequestParam("conversation_profile") MultipartFile conversation_profile, @AuthenticationPrincipal UserDetails_ user_details){
		if(conversation_profile == null || conversation_profile.isEmpty()) throw new IllegalArgumentException("Invalid Request");
		String[] cloud_upload = cloud_service.upload(conversation_profile, "");
		return ResponseEntity.ok(new ConversationProfile(cloud_upload[0]));
	}

	record AttachmentResponse(UUID id, String uri){}
	
	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE, value = "/message-attachment")
	ResponseEntity<List<AttachmentResponse>> message_attachment(@RequestParam("message_attachments") MultipartFile[] message_attachments, @AuthenticationPrincipal UserDetails_ user_details){
		if(message_attachments == null || message_attachments.length == 0) throw new IllegalArgumentException("Invalid Request");
		List<MessageAttachment> attachments = new ArrayList<>();
		for(int ordinal = 0; ordinal < message_attachments.length; ordinal++){
			MultipartFile message_attachment = message_attachments[ordinal];
			if(message_attachment == null || message_attachment.isEmpty()) throw new IllegalArgumentException("Invalid Attachment");
			String[] cloud_upload = cloud_service.upload(message_attachment, "");
			attachments.add(new MessageAttachment(cloud_upload[0], message_attachment.getName(), message_attachment.getContentType(), StringUtils.getFilenameExtension(message_attachment.getOriginalFilename()), message_attachment.getSize(), cloud_upload[1]));
		}
		List<UUID> attachment_ids = attachment_service.attachment(attachments);
		List<AttachmentResponse> response = new ArrayList<>();
		for(int attachment = 0; attachment < attachment_ids.size(); attachment++) response.add(new AttachmentResponse(attachment_ids.get(attachment), attachments.get(attachment).uri()));
		return ResponseEntity.ok(response);
	}

	@GetMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE, value = "/conversation-board")
	ResponseEntity<List<ConversationResponse>> conversation_board(@AuthenticationPrincipal UserDetails_ user_details){
		return ResponseEntity.ok(null);
	}
	
	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, value = "/sign-out")
	ResponseEntity<Void> sign_out(HttpServletResponse response){
		ResponseCookie access_cookie = ResponseCookie.from("access_token", "").httpOnly(true).path("/").maxAge(0).sameSite("Strict").secure(true).build();
		ResponseCookie refresh_cookie = ResponseCookie.from("refresh_token", "").httpOnly(true).path("/refresh").maxAge(0).sameSite("Strict").secure(true).build();
		response.addHeader(HttpHeaders.SET_COOKIE, access_cookie.toString());
		response.addHeader(HttpHeaders.SET_COOKIE, refresh_cookie.toString());
		return ResponseEntity.noContent().build();
	}

	@PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE, value = "/user/{id}")
    ResponseEntity<?> user(@PathVariable UUID id, @RequestBody @Valid UserFrame user_frame, @RequestParam("profile") MultipartFile profile, HttpServletResponse response){
        User user = null;
        switch(user_frame.user_request()){
            case id: {
                user = user_service.id(id);
                break;
            }
            case profile: {
                if(profile == null || profile.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Request, Missing Profile Field.");
                String[] cloud_upload = cloud_service.upload(profile, "");
                user_service.profile(id, cloud_upload[0]);
                break;
            }
            case display_name: {
                if(user_frame.display_name() == null || user_frame.display_name().isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Request, Missing First Name Field.");
                user_service.display_name(id, user_frame.display_name());
                break;
            }
            case username: {
                if(user_frame.username() == null || user_frame.username().isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Request, Missing Last Name Field.");
                user_service.username(id, user_frame.username());
                break;
            }
			case biography: {
                if(user_frame.biography() == null || user_frame.biography().isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Request, Missing Last Name Field.");
                user_service.biography(id, user_frame.biography());
                break;
            }
            case email: {
                if(user_frame.email() == null || user_frame.email().isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Request, Missing Email Field.");
                user_service.email(id, user_frame.email());
                break;
            }
            case email_verification: {
                user_service.email_verification();
                break;
            }
			case password: {
                if(user_frame.password() == null || user_frame.password().isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Request, Missing password Field.");
                user_service.password(id, user_frame.password());
                break;
            }
            case deleted: {
                user_service.deleted(id);
                break;
            }
            default: {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Request, Invalid Procedure.");
            }
        }
        if(user != null){
            return ResponseEntity.ok().body(new UserRequest(user.id(), user.profile(), user.display_name(), user.username(), user.biography(), user.email(), user.created()));
        } else return ResponseEntity.noContent().build();
    }

	record Test(String type, String name){}
	record Demo(String message){}

	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE, value = "/test")
	ResponseEntity<Demo> test(@RequestBody Test test){
		System.out.println(test.type());
		System.out.println(test.name());
		return ResponseEntity.ok(new Demo("Recieved Sink"));
	}
}

record SocketFrame(
	@NotNull(message = "Frame Request Is Required.")
	SocketRequest socket_request,
	@NotNull(message = "Client Id Is Required.")
	UUID client_id,
	@NotEmpty(message = "Conversation Members Is Required.")
	List<ConversationMember> conversation_members, // Sender is always first in the list
	UUID conversation_id,
	ConversationType conversation_type,
	String conversation_name,
	String conversation_profile,
	UUID message_id,
	UUID message_reply,
	MessageType message_type,
	String message_content,
	List<UUID> message_attachments,
	String message_reaction,
	List<UUID> message_acknowledgement // use to mark messages as delivered
){}

/*@RestControllerAdvice
class GlobalExceptionHandler{
	@MessageExceptionHandler(MessagingException.class)
	@SendToUser("/conversation/message")
	SocketResponse<T> gateway_error(MessagingException exception){
		if(exception.result() == 0) return new SocketResponse(SocketRequest.gateway_error, exception.client_id(), HttpStatus.FORBIDDEN.value(), null);
		else if(exception.result() > 1) return new SocketResponse(SocketRequest.gateway_error, exception.client_id(), HttpStatus.INTERNAL_SERVER_ERROR.value(), null);
		else return new SocketResponse(SocketRequest.gateway_error, exception.client_id(), exception.status(), null);
	}
}*/
