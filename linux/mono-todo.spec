# Not called "mono": Fedora already has a package of that name (the .NET runtime).
# Build with linux/build.sh, which passes the version from linux/version and the date.
%{!?app_version:%global app_version 0}
%{!?app_date:%global app_date 1970-01-01}
%global app_id io.github.moritz249.mono

Name:           mono-todo
Version:        %{app_version}
Release:        1
Summary:        One task at a time: a minimal to-do app with a focus timer
License:        MIT
URL:            https://moritz249.github.io/startpage/info/
Source0:        mono-todo
Source1:        %{app_id}.desktop
Source2:        %{app_id}.metainfo.xml
Source3:        icon-512.png
Source4:        icon-192.png
Source5:        LICENSE
BuildArch:      noarch

BuildRequires:  desktop-file-utils
BuildRequires:  appstream
Requires:       python3
Requires:       python3-gobject
Requires:       gtk4 >= 4.12
Requires:       webkitgtk6.0
Requires:       hicolor-icon-theme

%description
Mono shows one task at a time, with a focus timer and a board. This package is
a small window around the web app; the content comes from the website and stays
up to date by itself. Works offline after the first start.

%prep
cp %{SOURCE5} .

%build

%install
install -Dpm755 %{SOURCE0} %{buildroot}%{_bindir}/mono-todo
install -Dpm644 %{SOURCE1} %{buildroot}%{_datadir}/applications/%{app_id}.desktop
install -Dpm644 %{SOURCE2} %{buildroot}%{_metainfodir}/%{app_id}.metainfo.xml
install -Dpm644 %{SOURCE3} %{buildroot}%{_datadir}/icons/hicolor/512x512/apps/%{app_id}.png
install -Dpm644 %{SOURCE4} %{buildroot}%{_datadir}/icons/hicolor/192x192/apps/%{app_id}.png
sed -i 's/@VERSION@/%{version}/' %{buildroot}%{_bindir}/mono-todo %{buildroot}%{_metainfodir}/%{app_id}.metainfo.xml
sed -i 's/@DATE@/%{app_date}/' %{buildroot}%{_metainfodir}/%{app_id}.metainfo.xml

%check
desktop-file-validate %{buildroot}%{_datadir}/applications/%{app_id}.desktop
appstreamcli validate --no-net %{buildroot}%{_metainfodir}/%{app_id}.metainfo.xml

%files
%license LICENSE
%{_bindir}/mono-todo
%{_datadir}/applications/%{app_id}.desktop
%{_metainfodir}/%{app_id}.metainfo.xml
%{_datadir}/icons/hicolor/*/apps/%{app_id}.png
