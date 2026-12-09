package dev.robloxflags.app;

interface IShellService {
    String exec(String cmd);
    void destroy();
}