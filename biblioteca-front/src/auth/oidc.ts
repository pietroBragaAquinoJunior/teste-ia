import { UserManager, WebStorageStateStore } from 'oidc-client-ts'

const keycloakUrl = import.meta.env.VITE_KEYCLOAK_URL ?? 'http://localhost:8180'
const realm = import.meta.env.VITE_KEYCLOAK_REALM ?? 'biblioteca'
const clientId = import.meta.env.VITE_KEYCLOAK_CLIENT_ID ?? 'biblioteca-front'

export const apiUrl = import.meta.env.VITE_API_URL ?? 'http://localhost:8080'

export const userManager = new UserManager({
  authority: `${keycloakUrl}/realms/${realm}`,
  client_id: clientId,
  redirect_uri: `${window.location.origin}/callback`,
  silent_redirect_uri: `${window.location.origin}/silent-callback`,
  post_logout_redirect_uri: `${window.location.origin}/`,
  response_type: 'code',
  scope: 'openid profile email',
  automaticSilentRenew: true,
  userStore: new WebStorageStateStore({ store: window.localStorage }),
})
