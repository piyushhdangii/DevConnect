package com.devconnect.DevConnect;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@Transactional
class DevConnectApplicationTests {

	private final DeveloperService developerService;
	private final ProjectService projectService;
	private final SkillRepository skillRepository;

	@Autowired
	DevConnectApplicationTests(
			DeveloperService developerService,
			ProjectService projectService,
			SkillRepository skillRepository) {
		this.developerService = developerService;
		this.projectService = projectService;
		this.skillRepository = skillRepository;
	}

	@Test
	void contextLoads() {
	}

	@Test
	void projectFullAndPartialUpdatesKeepTechStackRelationshipManaged() {
		String token = UUID.randomUUID().toString();
		Skill skill = new Skill();
		skill.setName("test-" + token);
		skillRepository.saveAndFlush(skill);

		DeveloperResponse owner = developerService.createDeveloper(new CreateDeveloperRequest(
				"Test " + token,
				"test-" + token + "@example.invalid",
				"test-" + token,
				"Test profile",
				null,
				List.of(skill.getId()),
				null,
				null,
				1));

		ProjectResponse project = projectService.createProject(new CreateProjectRequest(
				"Test project " + token,
				"Initial description",
				List.of("initial-skill"),
				owner.id(),
				List.of(skill.getId()),
				null));

		ProjectResponse updated = projectService.replaceProject(project.projectId(), new UpdateProjectRequest(
				"Updated project " + token,
				"Full update description",
				List.of("full-update-skill"),
				owner.id(),
				List.of(skill.getId()),
				null)).orElseThrow();

		assertEquals(project.projectId(), updated.projectId());
		assertEquals(List.of(skill.getId()), updated.techStackIds());
		assertEquals(List.of("full-update-skill"), updated.skills());

		PatchProjectRequest patch = new PatchProjectRequest();
		patch.setTechStackIds(List.of(skill.getId()));
		patch.setSkills(List.of("partial-update-skill"));
		ProjectResponse partiallyUpdated = projectService.updateProject(project.projectId(), patch)
				.orElseThrow();

		assertEquals(project.projectId(), partiallyUpdated.projectId());
		assertEquals("Updated project " + token, partiallyUpdated.projectTitle());
		assertEquals("Full update description", partiallyUpdated.projectDescription());
		assertEquals(List.of(skill.getId()), partiallyUpdated.techStackIds());
		assertEquals(List.of("partial-update-skill"), partiallyUpdated.skills());
		assertNotNull(partiallyUpdated.projectCreatedAt());
	}
}
