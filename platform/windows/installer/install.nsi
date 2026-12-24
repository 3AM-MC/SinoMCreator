ManifestDPIAware true
Unicode true

!addplugindir "${NSIS_DIR}\Plugins\x86-unicode"
!addincludedir "${NSIS_DIR}\Include"

SetCompressor "bzip2" ; to improve installer open performance and its size

!include "MUI2.nsh"

!define MCREATOR_VERSION "%mcreator%"
!define BUILD "%build%"

!define BITS "64"

!searchreplace MCREATOR_VERSION_SHORT ${MCREATOR_VERSION} "." ""

Name "SinoMCreator ${MCREATOR_VERSION}"
BrandingText "SinoMCreator ${MCREATOR_VERSION}.${BUILD} - based on MCreator by Pylo"

!define MUI_PRODUCT "SinoMCreator"
!define MUI_ICON "..\..\platform\windows\installer\installer.ico"
!define MUI_UNICON "..\..\platform\windows\installer\uninstaller.ico"

RequestExecutionLevel admin

VIAddVersionKey ProductName      "SinoMCreator ${MCREATOR_VERSION} Installer"
VIAddVersionKey Comments         "Installer for SinoMCreator ${MCREATOR_VERSION}"
VIAddVersionKey CompanyName      "3AM contributors"
VIAddVersionKey FileVersion      "${MCREATOR_VERSION}.${BUILD}"
VIAddVersionKey LegalCopyright   "Copyright %year% 3AM contributors; based on MCreator by Pylo"
VIAddVersionKey FileDescription  "Installer for SinoMCreator ${MCREATOR_VERSION}.${BUILD}"
VIProductVersion                 "${MCREATOR_VERSION}.${BUILD}.0"

OutFile "SinoMCreator ${MCREATOR_VERSION} Windows ${BITS}bit.exe"

InstallDir "$PROGRAMFILES${BITS}\3AM\SinoMCreator"
!define INSTALLSIZE 306000

!define MUI_HEADERIMAGE
!define MUI_HEADERIMAGE_BITMAP "..\..\platform\windows\installer\installer.bmp"
!define MUI_WELCOMEFINISHPAGE_BITMAP "..\..\platform\windows\installer\installer_side.bmp"
!define MUI_UNWELCOMEFINISHPAGE_BITMAP "..\..\platform\windows\installer\installer_side.bmp"

!define MUI_LICENSEPAGE_TEXT_TOP "Read the license agreement below."

!define MUI_FINISHPAGE_RUN
!define MUI_FINISHPAGE_RUN_TEXT "Start SinoMCreator after finish"
!define MUI_FINISHPAGE_RUN_FUNCTION LaunchAsUser

!define MUI_ABORTWARNING

!insertmacro MUI_PAGE_WELCOME
!insertmacro MUI_PAGE_LICENSE ".\win${BITS}\LICENSE.txt"
!insertmacro MUI_PAGE_DIRECTORY
!insertmacro MUI_PAGE_INSTFILES
!insertmacro MUI_PAGE_FINISH

!define MUI_PAGE_CUSTOMFUNCTION_SHOW un.ModifyUnConfirm
!define MUI_PAGE_CUSTOMFUNCTION_LEAVE un.ModifyUnConfirmLeave
!insertmacro MUI_UNPAGE_WELCOME
UninstPage Custom un.LockedListShow un.LockedListLeave
!insertmacro MUI_UNPAGE_CONFIRM
!insertmacro MUI_UNPAGE_INSTFILES
!insertmacro MUI_UNPAGE_FINISH

!insertmacro MUI_LANGUAGE "English"

Function .onInit
ReadRegStr $0 HKLM "Software\Microsoft\Windows\CurrentVersion\Uninstall\${MUI_PRODUCT}" "UninstallString"

${If} $0 != ""
${AndIf} ${Cmd} `MessageBox MB_YESNO|MB_ICONQUESTION "Installer has detected a previous version of SinoMCreator installed. \
                 If you intend to install the new version in the same folder as the \
                 old version, you NEED to uninstall the old version first. \
                 Do you want to uninstall previous version?" /SD IDYES IDYES`
    Call UninstallPrevious
${EndIf}
FunctionEnd

Section "SinoMCreator ${MCREATOR_VERSION}" Installation
  SectionIn RO

  ;Do not install over an existing installation so files of different versions do not get mixed
  ${If} ${FileExists} "$INSTDIR\mcreator.exe"
  ${OrIf} ${FileExists} "$INSTDIR\lib\*.jar"
    MessageBox MB_OK|MB_ICONSTOP "SinoMCreator is already installed in this folder. Make sure SinoMCreator is not running, \
               uninstall it or delete this folder, then run this installer again." /SD IDOK
    Abort
  ${EndIf}

  ;Add files
  SetOutPath "$INSTDIR"

  File /r "win${BITS}\*"

  ;create desktop shortcut
  CreateShortCut "$DESKTOP\SinoMCreator.lnk" "$INSTDIR\mcreator.exe"

  ;create start menu entry
  CreateDirectory "$SMPROGRAMS\SinoMCreator"
  CreateShortCut "$SMPROGRAMS\SinoMCreator\SinoMCreator.lnk" "$INSTDIR\mcreator.exe"

  ;write uninstall information to the registry
  WriteRegStr HKLM "Software\Microsoft\Windows\CurrentVersion\Uninstall\${MUI_PRODUCT}" "DisplayName" "SinoMCreator ${MCREATOR_VERSION}"
  WriteRegStr HKLM "Software\Microsoft\Windows\CurrentVersion\Uninstall\${MUI_PRODUCT}" "Publisher" "3AM contributors"
  WriteRegStr HKLM "Software\Microsoft\Windows\CurrentVersion\Uninstall\${MUI_PRODUCT}" "DisplayVersion" "${MCREATOR_VERSION}.${BUILD}"
  WriteRegStr HKLM "Software\Microsoft\Windows\CurrentVersion\Uninstall\${MUI_PRODUCT}" "UninstallString" "$INSTDIR\uninstall.exe"
  WriteRegStr HKLM "Software\Microsoft\Windows\CurrentVersion\Uninstall\${MUI_PRODUCT}" "DisplayIcon" "$INSTDIR\mcreator.exe"
  WriteRegDWORD HKLM "Software\Microsoft\Windows\CurrentVersion\Uninstall\${MUI_PRODUCT}" "EstimatedSize" ${INSTALLSIZE}
  WriteRegDWORD HKLM "Software\Microsoft\Windows\CurrentVersion\Uninstall\${MUI_PRODUCT}" "NoModify" 1
  WriteRegDWORD HKLM "Software\Microsoft\Windows\CurrentVersion\Uninstall\${MUI_PRODUCT}" "NoRepair" 1

  ;add .mcreator file association
  WriteRegStr HKCR ".mcreator" "" "MCreatorWorkspaceFile"
  WriteRegStr HKCR "MCreatorWorkspaceFile" "" "SinoMCreator workspace file"
  WriteRegStr HKCR "MCreatorWorkspaceFile\shell" "" "open"
  WriteRegStr HKCR "MCreatorWorkspaceFile\DefaultIcon" "" "$INSTDIR\mcreator.exe,0"
  WriteRegStr HKCR "MCreatorWorkspaceFile\shell\edit" "" "Edit this SinoMCreator workspace"
  WriteRegStr HKCR "MCreatorWorkspaceFile\shell\edit\command" "" "$\"$INSTDIR\mcreator.exe$\" $\"%1$\""
  WriteRegStr HKCR "MCreatorWorkspaceFile\shell\open\command" "" "$\"$INSTDIR\mcreator.exe$\" $\"%1$\""

  WriteUninstaller "$INSTDIR\uninstall.exe"

SectionEnd

Var keepUserData
Var keepUserDataState

Function un.ModifyUnConfirm
    ${NSD_CreateCheckbox} 120u -25u 70% 20u "Keep settings, recent workspaces list, and caches"
    Pop $keepUserData
    SetCtlColors $keepUserData "" ${MUI_BGCOLOR}

    ${IfThen} $keepUserDataState == "" ${|} StrCpy $keepUserDataState 1 ${|}
    ${NSD_SetState} $keepUserData $keepUserDataState
FunctionEnd

Function un.ModifyUnConfirmLeave
    ${NSD_GetState} $keepUserData $keepUserDataState
FunctionEnd

Section "Uninstall"
  ;Delete Folders of SinoMCreator
  RMDir /r "$INSTDIR\jdk\*.*"
  RMDir /r "$INSTDIR\lib\*.*"
  RMDir /r "$INSTDIR\license\*.*"
  RMDir /r "$INSTDIR\plugins\*.*"

  ;Delete Files of SinoMCreator
  Delete "$INSTDIR\mcreator.exe"
  Delete "$INSTDIR\mcreator.bat"
  Delete "$INSTDIR\LICENSE.txt"

  ;Remove uninstaller
  Delete "$INSTDIR\uninstall.exe"

  ;Remove the installation directory
  RMDir "$INSTDIR"

  ;Remove shortcut
  Delete "$DESKTOP\SinoMCreator.lnk"

  ;Remove start menu entry
  Delete "$SMPROGRAMS\SinoMCreator\SinoMCreator.lnk"
  RMDir "$SMPROGRAMS\SinoMCreator"

  ;Delete user data if preserve option was not selected
  ${If} $keepUserDataState <> 1
    RMDir /r "$PROFILE\.mcreator\*.*"
  ${EndIf}

  ;Delete Uninstaller And Unistall Registry Entries
  DeleteRegKey HKLM "Software\${MUI_PRODUCT}"
  DeleteRegKey HKLM "Software\Microsoft\Windows\CurrentVersion\Uninstall\${MUI_PRODUCT}"

  DeleteRegKey HKCR "MCreatorWorkspaceFile"
  DeleteRegKey HKCR ".mcreator"
SectionEnd

Function UninstallPrevious
    ; Check for uninstaller.
    ReadRegStr $0 HKLM "Software\Microsoft\Windows\CurrentVersion\Uninstall\${MUI_PRODUCT}" "UninstallString"

    ${If} $0 != ""
        DetailPrint "Removing previous installation"

        Push $0
        Call GetParent
        Pop $1

        ; Run the uninstaller, dynamically passing /S if the current installer is running silently
        ${If} ${Silent}
            ExecWait '"$0" /S _?=$1'
        ${Else}
            ExecWait '"$0" _?=$1'
        ${EndIf}
    ${EndIf}
FunctionEnd

Function un.LockedListShow
  !insertmacro MUI_HEADER_TEXT 'Scanning for locked files' 'Clicking next will auto-close the programs listed below'
  LockedList::AddFile "$INSTDIR\jdk\bin\java.exe"
  LockedList::AddFile "$INSTDIR\jdk\bin\javaw.exe"
  LockedList::AddFolder "$INSTDIR\plugins"
  LockedList::AddFolder "$INSTDIR\lib"
  LockedList::Dialog /autonext /autoclosesilent
  Pop $R0
FunctionEnd

Function un.LockedListLeave
  StrCpy $R1 1
FunctionEnd

Function GetParent

  Exch $R0
  Push $R1
  Push $R2
  Push $R3

  StrCpy $R1 0
  StrLen $R2 $R0

  loop:
    IntOp $R1 $R1 + 1
    IntCmp $R1 $R2 get 0 get
    StrCpy $R3 $R0 1 -$R1
    StrCmp $R3 "\" get
  Goto loop

  get:
    StrCpy $R0 $R0 -$R1

    Pop $R3
    Pop $R2
    Pop $R1
    Exch $R0

FunctionEnd

Function LaunchAsUser
  Exec '"$WINDIR\explorer.exe" "$INSTDIR\mcreator.exe"'
FunctionEnd
