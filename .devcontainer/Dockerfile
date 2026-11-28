FROM mcr.microsoft.com/devcontainers/base:ubuntu-22.04

ARG USERNAME=codespace
ARG USER_UID=1000
ARG USER_GID=1000

# Android SDKバージョン
ENV ANDROID_SDK_ROOT=/home/${USERNAME}/android-sdk
ENV ANDROID_HOME=${ANDROID_SDK_ROOT}
ENV ANDROID_NDK_HOME=${ANDROID_SDK_ROOT}/ndk/25.1.8937393
ENV PATH=${ANDROID_SDK_ROOT}/cmdline-tools/latest/bin:${ANDROID_SDK_ROOT}/platform-tools:${ANDROID_SDK_ROOT}/emulator:${PATH}

# criação do usuário
RUN groupadd --gid ${USER_GID} ${USERNAME} \
    && useradd --uid ${USER_UID} --gid ${USER_GID} -m ${USERNAME} \
    && apt-get update && export DEBIAN_FRONTEND=noninteractive \
    && apt-get install -y --no-install-recommends \
        openjdk-17-jdk \
        git \
        curl \
        wget \
        unzip \
        zip \
        tar \
        libc6 \
        libncurses5 \
        libstdc++6 \
        lib32z1 \
        libbz2-1.0 \
        lib32stdc++6 \
    && rm -rf /var/lib/apt/lists/*

# Android Command Line Tools 설치
RUN mkdir -p ${ANDROID_SDK_ROOT}/cmdline-tools \
    && cd /tmp \
    && wget -q https://dl.google.com/android/repository/commandlinetools-linux-10406996_latest.zip -O cmdline-tools.zip \
    && unzip -q cmdline-tools.zip -d ${ANDROID_SDK_ROOT}/cmdline-tools \
    && mv ${ANDROID_SDK_ROOT}/cmdline-tools/cmdline-tools ${ANDROID_SDK_ROOT}/cmdline-tools/latest \
    && rm /tmp/cmdline-tools.zip

# 라이선스 동의 및 SDK 구성요소 설치
RUN yes | sdkmanager --licenses > /dev/null 2>&1 \
    && sdkmanager "platform-tools" "emulator" "platforms;android-34" "build-tools;34.0.0" > /dev/null 2>&1

# 소유권 변경
RUN chown -R ${USERNAME}:${USERNAME} ${ANDROID_SDK_ROOT}

USER ${USERNAME}

# Gradle 래퍼 사전 구성
WORKDIR /home/${USERNAME}/workspace

CMD ["/bin/bash"]
