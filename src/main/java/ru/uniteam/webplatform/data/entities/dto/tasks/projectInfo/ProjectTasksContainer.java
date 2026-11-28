package ru.uniteam.webplatform.data.entities.dto.tasks.projectInfo;

import ru.uniteam.webplatform.data.entities.dto.tasks.ProjectTaskGet;
import ru.uniteam.webplatform.data.entities.dto.tasks.userinfo.PrTaskInfo;

import java.util.List;

public record ProjectTasksContainer(
        List<ProjectTaskGet> tasks,
        PrTaskInfo projectAllInfo
) {
}
