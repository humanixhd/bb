-- // Services \\
local Players = game:GetService("Players")
local UserInputService = game:GetService("UserInputService")
local RunService = game:GetService("RunService")
local VirtualInputManager = game:GetService("VirtualInputManager")

local LocalPlayer = Players.LocalPlayer
local Camera = workspace.CurrentCamera

-- // Variables \\
local ToggleKey = Enum.KeyCode.B
local isEnabled = false

-- // UI Creation \\
local ScreenGui = Instance.new("ScreenGui")
ScreenGui.Name = "BladeBallUI"
ScreenGui.Parent = LocalPlayer:WaitForChild("PlayerGui")
ScreenGui.ResetOnSpawn = false

local MainFrame = Instance.new("Frame")
MainFrame.Name = "MainFrame"
MainFrame.Parent = ScreenGui
MainFrame.BackgroundColor3 = Color3.fromRGB(20, 20, 20)
MainFrame.Position = UDim2.new(0.5, -100, 0.1, 0)
MainFrame.Size = UDim2.new(0, 200, 0, 90)
MainFrame.Active = true
MainFrame.Draggable = true

local UICorner = Instance.new("UICorner")
UICorner.CornerRadius = UDim.new(0, 8)
UICorner.Parent = MainFrame

local Title = Instance.new("TextLabel")
Title.Parent = MainFrame
Title.BackgroundColor3 = Color3.fromRGB(30, 30, 30)
Title.Size = UDim2.new(1, 0, 0, 35)
Title.Font = Enum.Font.GothamBold
Title.Text = "Blade Ball Auto"
Title.TextColor3 = Color3.fromRGB(255, 255, 255)
Title.TextSize = 14

local TitleCorner = Instance.new("UICorner")
TitleCorner.CornerRadius = UDim.new(0, 8)
TitleCorner.Parent = Title

local StatusLabel = Instance.new("TextLabel")
StatusLabel.Parent = MainFrame
StatusLabel.BackgroundTransparency = 1
StatusLabel.Position = UDim2.new(0, 0, 0, 45)
StatusLabel.Size = UDim2.new(1, 0, 0, 35)
StatusLabel.Font = Enum.Font.Gotham
StatusLabel.Text = "Durum: KAPALI [B]"
StatusLabel.TextColor3 = Color3.fromRGB(255, 60, 60)
StatusLabel.TextSize = 13

-- // Parry Function \\
local function triggerParry()
    -- Klavyeden 'F' tuşuna basma simülasyonu (Blade Ball varsayılan parry tuşu)
    VirtualInputManager:SendKeyEvent(true, Enum.KeyCode.F, false, game)
    task.wait(0.05)
    VirtualInputManager:SendKeyEvent(false, Enum.KeyCode.F, false, game)
end

-- // Toggle Logic \\
local function toggleScript()
    isEnabled = not isEnabled
    if isEnabled then
        StatusLabel.Text = "Durum: AÇIK [B]"
        StatusLabel.TextColor3 = Color3.fromRGB(60, 255, 60)
    else
        StatusLabel.Text = "Durum: KAPALI [B]"
        StatusLabel.TextColor3 = Color3.fromRGB(255, 60, 60)
    end
end

UserInputService.InputBegan:Connect(function(input, gameProcessed)
    if not gameProcessed and input.KeyCode == ToggleKey then
        toggleScript()
    end
end)

-- // Main Loop (Auto Parry & Spam) \\
RunService.RenderStepped:Connect(function()
    if not isEnabled then return end
    
    local character = LocalPlayer.Character
    if not character or not character:FindFirstChild("HumanoidRootPart") then return end
    
    local rootPart = character.HumanoidRootPart
    local balls = workspace:FindFirstChild("Balls")
    
    if balls then
        for _, ball in ipairs(balls:GetChildren()) do
            if ball:GetAttribute("realBall") == true or ball.Name == "Ball" then
                local ballPos = ball.Position
                local ballVelocity = ball.AssemblyLinearVelocity
                local distance = (rootPart.Position - ballPos).Magnitude
                
                -- Topun hızına göre mesafe hesaplama ve otomatik vuruş
                local speed = ballVelocity.Magnitude
                local timeToReach = distance / math.max(speed, 1)
                
                -- Eğer top hedefe çok yaklaştıysa veya üstümüze geliyorsa tetikle
                if distance < 18 or timeToReach < 0.35 then
                    triggerParry()
                end
            end
        end
    end
end)
