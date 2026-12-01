package sorokin.java.course.operations.commands;

import org.springframework.stereotype.Component;
import sorokin.java.course.console.ConsoleInput;
import sorokin.java.course.operations.ConsoleOperationType;
import sorokin.java.course.operations.OperationCommand;
import sorokin.java.course.user.NewUser;
import sorokin.java.course.user.UserService;

@Component
public class CreateUserCommand implements OperationCommand {
    private final UserService userService;
    private final ConsoleInput consoleInput;

    public CreateUserCommand(UserService userService, ConsoleInput consoleInput) {
        this.userService = userService;
        this.consoleInput = consoleInput;
    }

    @Override
    public void execute() {
        String login = consoleInput.readRequiredString("Enter login:", "login");
        NewUser newUser = userService.createUser(login);
        System.out.printf( "User created: id=%d, login=%s, account: [ id=%d, amount=%s ]%n",
                newUser.user().getId(),
                newUser.user().getLogin(),
                newUser.account().getId(),
                newUser.account().getMoneyAmount());
    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.USER_CREATE;
    }
}
