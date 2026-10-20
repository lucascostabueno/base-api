package br.com.core.base.api.common.multitenancy;

import br.com.core.base.api.common.exception.BadRequestException;
import br.com.core.base.api.common.exception.ResourceNotFoundException;
import br.com.core.base.api.common.exception.TenantAccessDeniedException;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static br.com.core.base.api.common.constant.SecurityConstants.HEADER_ACTING_TENANT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TenantInterceptorFilterTest {

  private static final UUID TENANT = UUID.randomUUID();
  private static final UUID PARENT = UUID.randomUUID();
  private static final UUID OTHER = UUID.randomUUID();

  private final Map<UUID, TenantNode> companies = new HashMap<>();
  private final AtomicReference<Optional<TenantScope>> lookupScope = new AtomicReference<>();
  private final TenantDirectory directory = new TenantDirectory() {
    @Override
    public Optional<TenantNode> findVisible(UUID tenantId) {
      lookupScope.set(TenantContext.current());
      return Optional.ofNullable(companies.get(tenantId));
    }

    @Override
    public Set<UUID> findBranchIds(UUID matrixId) {
      return companies.values().stream().filter(node -> node.isChildOf(matrixId))
          .map(TenantNode::id).collect(Collectors.toSet());
    }
  };
  private final AtomicReference<Exception> resolved = new AtomicReference<>();
  private final HandlerExceptionResolver resolver = (req, res, handler, ex) -> {
    resolved.set(ex);
    return new ModelAndView();
  };
  private final TenantInterceptorFilter filter = new TenantInterceptorFilter(directory, resolver);
  private final AtomicReference<Optional<TenantScope>> captured = new AtomicReference<>();
  private final FilterChain capturingChain = (req, res) -> captured.set(TenantContext.current());

  @AfterEach
  void clearSecurityContext() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void bindsScopeFromJwtOnlyDuringTheRequest() throws Exception {
    authenticate(UserType.BRANCH_OPERATOR, Optional.of(PARENT));

    filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), capturingChain);

    assertThat(captured.get()).contains(new TenantScope.Branch(TENANT, PARENT));
    assertThat(TenantContext.current()).isEmpty();
  }

  @Test
  void anonymousRequestProceedsWithoutScope() throws Exception {
    SecurityContextHolder.getContext().setAuthentication(new AnonymousAuthenticationToken("key",
        "anonymous", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")));

    filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), capturingChain);

    assertThat(captured.get()).isEmpty();
  }

  @Test
  void globalOperatorCanActAsAnotherTenantViaHeader() throws Exception {
    authenticate(UserType.GLOBAL_OPERATOR, Optional.empty());
    companies.put(OTHER, new TenantNode(OTHER, Optional.empty()));

    filter.doFilter(withActingTenant(OTHER.toString()), new MockHttpServletResponse(),
        capturingChain);

    assertThat(captured.get()).contains(new TenantScope.Global(TENANT, OTHER));
    assertThat(lookupScope.get()).contains(new TenantScope.Global(TENANT, TENANT));
  }

  @Test
  void matrixCanActAsItsOwnBranchViaHeader() throws Exception {
    authenticate(UserType.MATRIX_ADMIN, Optional.empty());
    companies.put(OTHER, new TenantNode(OTHER, Optional.of(TENANT)));

    filter.doFilter(withActingTenant(OTHER.toString()), new MockHttpServletResponse(),
        capturingChain);

    assertThat(captured.get()).contains(new TenantScope.Matrix(TENANT, OTHER, Set.of(OTHER)));
    assertThat(lookupScope.get()).contains(new TenantScope.Matrix(TENANT, TENANT, Set.of(OTHER)));
  }

  @Test
  void matrixScopeIsExpandedWithBranchesFromTheDirectory() throws Exception {
    authenticate(UserType.MATRIX_ADMIN, Optional.empty());
    companies.put(OTHER, new TenantNode(OTHER, Optional.of(TENANT)));
    companies.put(PARENT, new TenantNode(PARENT, Optional.empty()));

    filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), capturingChain);

    assertThat(captured.get()).hasValueSatisfying(scope -> assertThat(scope)
        .isInstanceOfSatisfying(TenantScope.Matrix.class,
            matrix -> assertThat(matrix.visibleTenantIds()).containsExactlyInAnyOrder(TENANT, OTHER)));
  }

  @Test
  void matrixCannotActAsCompanyOutsideItsHierarchy() throws Exception {
    authenticate(UserType.MATRIX_ADMIN, Optional.empty());
    companies.put(OTHER, new TenantNode(OTHER, Optional.of(PARENT)));

    filter.doFilter(withActingTenant(OTHER.toString()), new MockHttpServletResponse(),
        capturingChain);

    assertThat(resolved.get()).isInstanceOf(TenantAccessDeniedException.class);
    assertThat(captured.get()).isNull();
  }

  @Test
  void branchCannotActAsAnotherTenantWithoutQueryingTheDirectory() throws Exception {
    authenticate(UserType.BRANCH_OPERATOR, Optional.of(PARENT));

    filter.doFilter(withActingTenant(PARENT.toString()), new MockHttpServletResponse(),
        capturingChain);

    assertThat(resolved.get()).isInstanceOf(TenantAccessDeniedException.class);
    assertThat(lookupScope.get()).isNull();
    assertThat(captured.get()).isNull();
  }

  @Test
  void actingAsOwnTenantSkipsTheDirectoryLookup() throws Exception {
    authenticate(UserType.BRANCH_OPERATOR, Optional.of(PARENT));

    filter.doFilter(withActingTenant(TENANT.toString()), new MockHttpServletResponse(),
        capturingChain);

    assertThat(captured.get()).contains(new TenantScope.Branch(TENANT, PARENT));
    assertThat(lookupScope.get()).isNull();
  }

  @Test
  void unknownActingTenantIsResolvedAsNotFound() throws Exception {
    authenticate(UserType.GLOBAL_OPERATOR, Optional.empty());

    filter.doFilter(withActingTenant(OTHER.toString()), new MockHttpServletResponse(),
        capturingChain);

    assertThat(resolved.get()).isInstanceOf(ResourceNotFoundException.class);
    assertThat(captured.get()).isNull();
  }

  @Test
  void malformedActingTenantHeaderIsABadRequest() throws Exception {
    authenticate(UserType.GLOBAL_OPERATOR, Optional.empty());

    filter.doFilter(withActingTenant("../../etc"), new MockHttpServletResponse(), capturingChain);

    assertThat(resolved.get()).isInstanceOf(BadRequestException.class);
    assertThat(captured.get()).isNull();
  }

  @Test
  void tokenWithoutTenantClaimsIsTreatedAsInvalidToken() {
    SecurityContextHolder.getContext()
        .setAuthentication(new JwtAuthenticationToken(TenantJwtClaimsTest.jwt(Map.of("sub", "u"))));

    assertThatThrownBy(() -> filter.doFilter(new MockHttpServletRequest(),
        new MockHttpServletResponse(), capturingChain))
        .isInstanceOf(InvalidBearerTokenException.class);
    assertThat(captured.get()).isNull();
  }

  private static MockHttpServletRequest withActingTenant(String tenantId) {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader(HEADER_ACTING_TENANT, tenantId);
    return request;
  }

  private static void authenticate(UserType userType, Optional<UUID> parentId) {
    Map<String, Object> claims = TenantJwtClaimsTest.issue(userType, TENANT, parentId);
    SecurityContextHolder.getContext()
        .setAuthentication(new JwtAuthenticationToken(TenantJwtClaimsTest.jwt(claims)));
  }
}
