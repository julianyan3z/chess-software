/** Contract used by the player session to remember its token between visits. */
export class SessionTokenStoragePort {
  readToken() { throw new Error('readToken is not implemented'); }
  saveToken(token) { throw new Error('saveToken is not implemented'); }
  removeToken() { throw new Error('removeToken is not implemented'); }
}
