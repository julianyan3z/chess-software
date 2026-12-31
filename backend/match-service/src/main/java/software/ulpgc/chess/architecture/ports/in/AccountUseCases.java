package software.ulpgc.chess.architecture.ports.in;

/** Groups the account operations offered to the input adapters. */
public record AccountUseCases(RegisterPlayerUseCase registerPlayer, LoginPlayerUseCase loginPlayer,
                              AuthenticatePlayerUseCase authenticatePlayer) {
}
